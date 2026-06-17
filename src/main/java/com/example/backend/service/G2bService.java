package com.example.backend.service;

import com.example.backend.entity.G2b;
import com.example.backend.mapper.G2bMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

@Service
public class G2bService {

    private static final Logger log = LoggerFactory.getLogger(G2bService.class);
    private static final String API_URL = "http://apis.data.go.kr/1230000/ad/BidPublicInfoService/getBidPblancListInfoServcPPSSrch";
    private static final String SMS_SERVER = "http://210.116.96.22/SMS-API/server.inc.UTF8.php";

    @Value("${g2b.service-key:}")
    private String serviceKey;

    @Value("${g2b.sms-from:01038708248}")
    private String smsFrom;

    @Value("${g2b.sms-to:01042329432,01040522295,01067540927}")
    private String smsToList;

    @Value("${g2b.sms-id:sjk1973}")
    private String smsId;

    @Value("${g2b.sms-pwd:simjk!Q73}")
    private String smsPwd;

    @Value("${g2b.keyword:회계}")
    private String defaultKeyword;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final G2bMapper g2bMapper;

    // 스케줄러
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private ScheduledFuture<?> runHandle;
    private volatile boolean running = false;
    private volatile Map<String, Object> latestResult = new LinkedHashMap<>();
    private volatile int runCount = 0;

    public G2bService(G2bMapper g2bMapper) {
        this.g2bMapper = g2bMapper;
    }

    /**
     * 20초 간격 스케줄 시작 (원본 ApiCallCtr 동일)
     */
    public synchronized Map<String, Object> start(String keyword) {
        if (running) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("message", "이미 실행 중입니다.");
            r.put("running", true);
            return r;
        }

        String kw = (keyword == null || keyword.isBlank()) ? defaultKeyword : keyword;
        running = true;
        runCount = 0;
        latestResult = new LinkedHashMap<>();

        Runnable runnable = () -> {
            runCount++;
            log.info(">>>g2b 스케줄 실행 #{}", runCount);
            Map<String, Object> result = fetchAndNotify(kw);
            result.put("runCount", runCount);
            result.put("running", true);
            latestResult = result;
        };

        runHandle = scheduler.scheduleAtFixedRate(runnable, 0, 20, TimeUnit.SECONDS);

        // 365일 후 자동 중지 (원본과 동일)
        scheduler.schedule(() -> {
            if (runHandle != null) runHandle.cancel(true);
            running = false;
        }, 365, TimeUnit.DAYS);

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("message", "스케줄 시작 (20초 간격)");
        r.put("running", true);
        r.put("keyword", kw);
        return r;
    }

    /**
     * 스케줄 중지
     */
    public synchronized Map<String, Object> stop() {
        if (runHandle != null) {
            runHandle.cancel(true);
            runHandle = null;
        }
        running = false;

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("message", "스케줄 중지됨");
        r.put("running", false);
        r.put("totalRunCount", runCount);
        return r;
    }

    /**
     * 현재 상태 + 최근 조회 결과 반환
     */
    public Map<String, Object> getStatus() {
        Map<String, Object> r = new LinkedHashMap<>(latestResult);
        r.put("running", running);
        r.put("runCount", runCount);
        return r;
    }

    /**
     * 조달청 공고 조회 + 신규 공고 SMS 발송
     */
    private Map<String, Object> fetchAndNotify(String keyword) {
        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, String>> items = new ArrayList<>();
        List<String> sentList = new ArrayList<>();
        int totalCount = 0;

        if (keyword == null || keyword.isBlank()) keyword = defaultKeyword;

        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd");
        SimpleDateFormat fmt1 = new SimpleDateFormat("yyyy.MM.dd a HH:mm:ss");
        Date dt = new Date();
        String today = fmt.format(dt);

        try {
            StringBuilder urlBuilder = new StringBuilder(API_URL);
            urlBuilder.append("?ServiceKey=").append(serviceKey);
            urlBuilder.append("&numOfRows=").append(enc("10"));
            urlBuilder.append("&pageNo=").append(enc("1"));
            urlBuilder.append("&inqryDiv=").append(enc("1"));
            urlBuilder.append("&inqryBgnDt=").append(enc(today + "0000"));
            urlBuilder.append("&inqryEndDt=").append(enc(today + "2359"));
            urlBuilder.append("&bidNtceNm=").append(enc(keyword));
            urlBuilder.append("&intrntnlDivCd=").append(enc("1"));
            urlBuilder.append("&bidClseExcpYn=").append(enc("Y"));
            urlBuilder.append("&type=").append(enc("json"));

            // 빈 파라미터들 (원본 소스와 동일)
            for (String p : new String[]{"ntceInsttCd","ntceInsttNm","dminsttCd","dminsttNm",
                    "refNo","prtcptLmtRgnCd","prtcptLmtRgnNm","indstrytyCd","indstrytyNm",
                    "presmptPrceBgn","presmptPrceEnd","dtilPrdctClsfcNo","masYn","prcrmntReqNo"}) {
                urlBuilder.append("&").append(enc(p)).append("=").append(enc(""));
            }

            URL url = new URI(urlBuilder.toString()).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Content-type", "application/json");

            BufferedReader rd;
            if (conn.getResponseCode() >= 200 && conn.getResponseCode() <= 300) {
                rd = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            } else {
                rd = new BufferedReader(new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
            }

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = rd.readLine()) != null) sb.append(line);
            rd.close();
            conn.disconnect();

            log.info(">>>api 시작 시간 : {}", fmt1.format(dt));

            JsonNode root = objectMapper.readTree(sb.toString());
            JsonNode body = root.path("response").path("body");
            totalCount = body.path("totalCount").asInt(0);
            JsonNode itemArray = body.path("items");

            if (itemArray.isArray()) {
                String[] smsTo = smsToList.split(",");

                for (JsonNode tempObj : itemArray) {
                    String bidNtceNo = tempObj.path("bidNtceNo").asText("");
                    String bidNtceNm = tempObj.path("bidNtceNm").asText("");
                    String bidNtceDt = tempObj.path("bidNtceDt").asText("");

                    log.info(">>>공고명 : {}", bidNtceNm);

                    Map<String, String> row = new LinkedHashMap<>();
                    row.put("bidNtceNo", bidNtceNo);
                    row.put("bidNtceNm", bidNtceNm);
                    row.put("bidNtceDt", bidNtceDt);
                    row.put("ntceInsttNm", tempObj.path("ntceInsttNm").asText(""));
                    row.put("dminsttNm", tempObj.path("dminsttNm").asText(""));
                    row.put("presmptPrce", tempObj.path("presmptPrce").asText(""));
                    row.put("bidNtceUrl", tempObj.path("bidNtceUrl").asText(""));

                    // DB에서 중복 체크
                    int cnt = g2bMapper.countByBidntceno(bidNtceNo);

                    if (cnt == 0) {
                        // SMS 발송
                        for (String to : smsTo) {
                            try {
                                smsSend(to.trim(), smsFrom, bidNtceNm, "0", smsId, smsPwd);
                            } catch (Exception e) {
                                log.error("SMS 발송 실패 to={}", to, e);
                            }
                        }
                        // DB 저장
                        G2b g2b = new G2b();
                        g2b.setBidntceno(bidNtceNo);
                        g2b.setBidntcenm(bidNtceNm);
                        g2b.setInsertdate(bidNtceDt);
                        g2bMapper.insert(g2b);

                        row.put("smsSent", "Y");
                        sentList.add(bidNtceNm);
                    } else {
                        row.put("smsSent", "N");
                    }
                    items.add(row);
                }
            }
        } catch (Exception e) {
            log.error("조달청 API 호출 실패", e);
            result.put("error", e.getMessage());
        }

        result.put("totalCount", totalCount);
        result.put("items", items);
        result.put("smsSentCount", sentList.size());
        result.put("smsSentList", sentList);
        result.put("searchTime", fmt1.format(new Date()));
        return result;
    }

    /**
     * SMS 발송 (아이네트 SMS 호스팅)
     */
    private void smsSend(String to, String from, String msg, String date, String id, String pwd) throws Exception {
        URL u = new URI(SMS_SERVER).toURL();
        HttpURLConnection conn = (HttpURLConnection) u.openConnection();
        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.setAllowUserInteraction(false);
        conn.setRequestProperty("Content-Type", "text/xml");
        conn.setRequestMethod("POST");

        OutputStream out = conn.getOutputStream();
        OutputStreamWriter wout = new OutputStreamWriter(out, "euc-kr");
        wout.write("<?xml version=\"1.0\"?>");
        wout.write("<methodCall>");
        wout.write("<methodName>this.smsServer</methodName>\r\n");
        wout.write("<params>\r\n");

        String[] params = {to, from, msg, date, id, pwd};
        for (String param : params) {
            wout.write("<param>\r\n<value>\r\n<base64>");
            wout.write(base64Encode(URLEncoder.encode(param.trim(), "EUC-KR")));
            wout.write("</base64>\r\n</value>\r\n</param>\r\n");
        }

        wout.write("</params>\r\n</methodCall>");
        wout.flush();
        out.close();

        // 응답 읽기
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "euc-kr"));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) response.append(line);
        reader.close();
        conn.disconnect();

        log.info("SMS 발송 완료 to={}, 응답={}", to, response);
    }

    private String base64Encode(String str) {
        return Base64.getEncoder().encodeToString(str.getBytes(StandardCharsets.ISO_8859_1));
    }

    private String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
