package com.example.backend.controller;

import com.example.backend.dto.PageResponse;
import com.example.backend.entity.ComUser;
import com.example.backend.entity.SignDoc;
import com.example.backend.entity.SignDocType;
import com.example.backend.service.SignService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sign")
public class SignController {

    private final SignService signService;

    public SignController(SignService signService) {
        this.signService = signService;
    }

    // DocType admin
    @GetMapping("/doctype")
    public ResponseEntity<PageResponse<SignDocType>> findDocTypes(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(signService.findDocTypes(keyword, page, size));
    }

    @GetMapping("/doctype/{dtno}")
    public ResponseEntity<SignDocType> findDocTypeByDtno(@PathVariable Integer dtno) {
        return ResponseEntity.ok(signService.findDocTypeByDtno(dtno));
    }

    @PostMapping("/doctype")
    public ResponseEntity<Void> createDocType(@RequestBody SignDocType docType) {
        signService.createDocType(docType);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/doctype/{dtno}")
    public ResponseEntity<Void> updateDocType(@PathVariable Integer dtno,
                                              @RequestBody SignDocType docType) {
        docType.setDtno(dtno);
        signService.updateDocType(docType);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/doctype/{dtno}")
    public ResponseEntity<Void> deleteDocType(@PathVariable Integer dtno) {
        signService.deleteDocType(dtno);
        return ResponseEntity.ok().build();
    }

    // Sign docs for approver
    @GetMapping("/docs")
    public ResponseEntity<PageResponse<SignDoc>> findDocs(
            @RequestParam(defaultValue = "false") boolean signed,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        return ResponseEntity.ok(signService.findDocs(user.getUserno(), signed, keyword, page, size));
    }

    // My docs
    @GetMapping("/mydocs")
    public ResponseEntity<PageResponse<SignDoc>> findMyDocs(
            @RequestParam(required = false) Integer docstatus,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        return ResponseEntity.ok(signService.findMyDocs(user.getUserno(), docstatus, keyword, page, size));
    }

    @GetMapping("/doc/{docno}")
    public ResponseEntity<Map<String, Object>> findDocByDocno(@PathVariable Long docno) {
        SignDoc doc = signService.findDocByDocno(docno);
        if (doc == null) return ResponseEntity.notFound().build();
        List<Map<String, Object>> signs = signService.findSigns(docno);
        return ResponseEntity.ok(Map.of("doc", doc, "signs", signs));
    }

    @GetMapping("/lastsigns")
    public ResponseEntity<List<Map<String, Object>>> findLastSigns(
            @RequestParam Integer dtno, HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        return ResponseEntity.ok(signService.findLastSigns(user.getUserno(), dtno));
    }

    @PostMapping("/doc")
    @SuppressWarnings("unchecked")
    public ResponseEntity<SignDoc> createDoc(@RequestBody Map<String, Object> body,
                                             HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        SignDoc doc = parseDoc(body, user);
        List<Map<String, Object>> signs = (List<Map<String, Object>>) body.get("signs");
        return ResponseEntity.ok(signService.createDoc(doc, signs));
    }

    @PutMapping("/doc/{docno}")
    @SuppressWarnings("unchecked")
    public ResponseEntity<Void> updateDoc(@PathVariable Long docno,
                                          @RequestBody Map<String, Object> body,
                                          HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        SignDoc doc = parseDoc(body, user);
        doc.setDocno(docno);
        List<Map<String, Object>> signs = (List<Map<String, Object>>) body.get("signs");
        signService.updateDoc(doc, signs);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/doc/{docno}")
    public ResponseEntity<Void> deleteDoc(@PathVariable Long docno) {
        signService.deleteDoc(docno);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/doc/{docno}/approve")
    public ResponseEntity<?> approve(@PathVariable Long docno,
                                     @RequestBody Map<String, Object> body,
                                     HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        int result = ((Number) body.get("ssresult")).intValue();
        String comment = (String) body.getOrDefault("sscomment", "");
        try {
            signService.approve(docno, user.getUserno(), result, comment);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(403).body(Map.of("message", e.getMessage()));
        }
        return ResponseEntity.ok().build();
    }

    @PostMapping("/doc/{docno}/cancel")
    public ResponseEntity<Void> cancelDoc(@PathVariable Long docno) {
        signService.cancelDoc(docno);
        return ResponseEntity.ok().build();
    }

    private SignDoc parseDoc(Map<String, Object> body, ComUser user) {
        SignDoc doc = new SignDoc();
        doc.setDoctitle((String) body.get("doctitle"));
        doc.setDoccontents((String) body.get("doccontents"));
        doc.setDocsignpath((String) body.get("docsignpath"));
        Object dtno = body.get("dtno");
        if (dtno != null) doc.setDtno(((Number) dtno).intValue());
        doc.setUserno(user.getUserno());
        doc.setDeptnm(user.getDeptnm());
        return doc;
    }
}
