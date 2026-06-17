package com.example.backend.service;

import com.example.backend.dto.PageResponse;
import com.example.backend.entity.SignDoc;
import com.example.backend.entity.SignDocType;
import com.example.backend.mapper.SignMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SignService {

    private final SignMapper signMapper;

    public SignService(SignMapper signMapper) {
        this.signMapper = signMapper;
    }

    // DocType
    public PageResponse<SignDocType> findDocTypes(String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<SignDocType> list = signMapper.findDocTypes(keyword, offset, size);
        int total = signMapper.countDocTypes(keyword);
        return new PageResponse<>(list, total, page, size);
    }

    public SignDocType findDocTypeByDtno(Integer dtno) {
        return signMapper.findDocTypeByDtno(dtno);
    }

    public void createDocType(SignDocType docType) {
        signMapper.insertDocType(docType);
    }

    public void updateDocType(SignDocType docType) {
        signMapper.updateDocType(docType);
    }

    public void deleteDocType(Integer dtno) {
        signMapper.deleteDocType(dtno);
    }

    // Docs for approver
    public PageResponse<SignDoc> findDocs(Integer userno, boolean signed, String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<SignDoc> list = signMapper.findDocs(userno, signed, keyword, offset, size);
        int total = signMapper.countDocs(userno, signed, keyword);
        return new PageResponse<>(list, total, page, size);
    }

    // My docs
    public PageResponse<SignDoc> findMyDocs(Integer userno, Integer docstatus, String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<SignDoc> list = signMapper.findMyDocs(userno, docstatus, keyword, offset, size);
        int total = signMapper.countMyDocs(userno, docstatus, keyword);
        return new PageResponse<>(list, total, page, size);
    }

    public SignDoc findDocByDocno(Long docno) {
        SignDoc doc = signMapper.findDocByDocno(docno);
        if (doc != null) {
            doc.setDocsignpath(null); // will be in signs list
        }
        return doc;
    }

    public List<Map<String, Object>> findSigns(Long docno) {
        return signMapper.findSigns(docno);
    }

    public List<Map<String, Object>> findLastSigns(Integer userno, Integer dtno) {
        return signMapper.findLastSigns(userno, dtno);
    }

    public SignDoc createDoc(SignDoc doc, List<Map<String, Object>> signs) {
        doc.setDocstatus("1");
        signMapper.insertDoc(doc);
        if (signs != null) {
            for (Map<String, Object> sign : signs) {
                sign.put("docno", doc.getDocno());
                sign.put("ssresult", 0);
                signMapper.insertSign(sign);
            }
        }
        return doc;
    }

    public void updateDoc(SignDoc doc, List<Map<String, Object>> signs) {
        signMapper.updateDoc(doc);
        signMapper.deleteSigns(doc.getDocno());
        if (signs != null) {
            for (Map<String, Object> sign : signs) {
                sign.put("docno", doc.getDocno());
                sign.put("ssresult", 0);
                signMapper.insertSign(sign);
            }
        }
    }

    public void deleteDoc(Long docno) {
        signMapper.deleteDoc(docno);
    }

    // 결재 결과값 상수 (SGN_SIGN.SSRESULT)
    private static final int RESULT_APPROVED = 1; // 승인
    private static final int RESULT_REJECTED = 2; // 반려

    // 문서 상태값 상수 (SGN_DOC.DOCSTATUS)
    private static final int DOCSTATUS_IN_PROGRESS = 1; // 결재 진행 중
    private static final int DOCSTATUS_REJECTED    = 2; // 반려
    private static final int DOCSTATUS_COMPLETED   = 3; // 결재 완료

    /**
     * 결재선의 현재 단계를 처리하고 문서 상태를 갱신한다.
     *
     * 처리 규칙:
     * - 반려(result=2): 남은 단계와 무관하게 즉시 문서를 반려 상태로 전환한다 (단락 처리).
     * - 승인(result=1) + 다음 단계 없음: 모든 결재가 완료되었으므로 완료 상태로 전환한다.
     * - 승인(result=1) + 다음 단계 있음: 문서를 다음 결재자 단계로 진행시킨다.
     *
     * @param docno   결재 문서 번호
     * @param userno  결재자 사용자 번호
     * @param result  결재 결과 (1=승인, 2=반려)
     * @param comment 결재 의견
     */
    public void approve(Long docno, Integer userno, int result, String comment) {
        // 0이 반환되면 해당 사용자는 이 문서의 현재 결재자가 아니다 (권한 없음)
        int affected = signMapper.updateSign(docno, userno, result, comment);
        if (affected == 0) {
            throw new IllegalStateException("결재 권한이 없거나 이미 처리된 결재입니다.");
        }

        if (result == RESULT_REJECTED) {
            // 반려: 남은 단계와 무관하게 즉시 문서를 반려 상태로 전환 (단락 처리)
            signMapper.updateDocStatus(docno, DOCSTATUS_REJECTED, false);
            return;
        }

        // 승인: 아직 결재하지 않은 다음 단계가 있는지 확인한다
        boolean hasPendingStep = signMapper.existsPendingStep(docno);
        if (hasPendingStep) {
            // 다음 결재자 단계로 진행 (DOCSTEP + 1)
            signMapper.updateDocStatus(docno, DOCSTATUS_IN_PROGRESS, true);
        } else {
            // 모든 결재가 완료됨
            signMapper.updateDocStatus(docno, DOCSTATUS_COMPLETED, false);
        }
    }

    public void cancelDoc(Long docno) {
        signMapper.cancelDoc(docno);
    }
}
