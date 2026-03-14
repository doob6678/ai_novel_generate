package cn.feizhu.aimarket.model.enums;

import lombok.Data;
import lombok.Getter;

@Getter
public enum FileDirBizEnums {

    BOOK("电子书", "book"),
    DOC("文档", "doc"),
    IMG("图片", "img"),
    OTHER("其他", "other");

    private final String bizName;

    private final String value;

    FileDirBizEnums(String bizName, String value) {
        this.bizName = bizName;
        this.value = value;
    }


    public static FileDirBizEnums getEnumsByValue(String value) {
        for (FileDirBizEnums fileDirBizEnums : FileDirBizEnums.values()) {
            if (fileDirBizEnums.getValue().equals(value)) {
                return fileDirBizEnums;
            }
        }
        return null;
    }



}
