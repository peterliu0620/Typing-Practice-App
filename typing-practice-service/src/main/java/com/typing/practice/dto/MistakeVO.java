package com.typing.practice.dto;

import com.typing.practice.entity.Mistake;
import lombok.Data;

/**
 * 错题本条目视图对象
 */
@Data
public class MistakeVO {

    private Long id;
    private String type;
    private Long refId;
    private String title;
    private String translation;
    private int errorCount;
    private int masteredCount;
    private boolean mastered;
    private String lastErrorAt;

    public static MistakeVO from(Mistake m) {
        MistakeVO vo = new MistakeVO();
        vo.setId(m.getId());
        vo.setType(m.getType());
        vo.setRefId(m.getRefId());
        vo.setTitle(m.getTitle());
        vo.setTranslation(m.getTranslation());
        vo.setErrorCount(m.getErrorCount());
        vo.setMasteredCount(m.getMasteredCount());
        vo.setMastered(m.isMastered());
        vo.setLastErrorAt(m.getLastErrorAt().toString());
        return vo;
    }
}
