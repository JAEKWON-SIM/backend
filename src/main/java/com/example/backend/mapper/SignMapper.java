package com.example.backend.mapper;

import com.example.backend.entity.SignDoc;
import com.example.backend.entity.SignDocType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SignMapper {
    // DocType (admin)
    List<SignDocType> findDocTypes(@Param("keyword") String keyword,
                                   @Param("offset") int offset, @Param("limit") int limit);
    int countDocTypes(@Param("keyword") String keyword);
    SignDocType findDocTypeByDtno(Integer dtno);
    void insertDocType(SignDocType docType);
    void updateDocType(SignDocType docType);
    void deleteDocType(Integer dtno);

    // Doc (sign list for approver)
    List<SignDoc> findDocs(@Param("userno") Integer userno, @Param("signed") boolean signed,
                           @Param("keyword") String keyword,
                           @Param("offset") int offset, @Param("limit") int limit);
    int countDocs(@Param("userno") Integer userno, @Param("signed") boolean signed,
                  @Param("keyword") String keyword);

    // Doc (my docs)
    List<SignDoc> findMyDocs(@Param("userno") Integer userno, @Param("docstatus") Integer docstatus,
                             @Param("keyword") String keyword,
                             @Param("offset") int offset, @Param("limit") int limit);
    int countMyDocs(@Param("userno") Integer userno, @Param("docstatus") Integer docstatus,
                    @Param("keyword") String keyword);

    SignDoc findDocByDocno(Long docno);
    void insertDoc(SignDoc doc);
    void updateDoc(SignDoc doc);
    void deleteDoc(Long docno);

    // Sign lines
    List<Map<String, Object>> findSigns(Long docno);
    List<Map<String, Object>> findLastSigns(@Param("userno") Integer userno, @Param("dtno") Integer dtno);
    void deleteSigns(Long docno);
    void insertSign(Map<String, Object> sign);

    // Approval action
    /** 결재 결과를 기록한다. 해당 결재자의 현재 단계가 없으면 0을 반환한다. */
    int updateSign(@Param("docno") Long docno, @Param("userno") Integer userno,
                   @Param("ssresult") int ssresult, @Param("sscomment") String sscomment);
    /** 해당 문서에 아직 결재하지 않은 다음 단계가 존재하는지 확인한다 */
    boolean existsPendingStep(Long docno);
    void updateDocStatus(@Param("docno") Long docno, @Param("docstatus") int docstatus,
                         @Param("advance") boolean advance);
    void cancelDoc(Long docno);
}
