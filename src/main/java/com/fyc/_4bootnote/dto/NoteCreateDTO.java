package com.fyc._4bootnote.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建笔记的请求体 —— 前端能传什么，这里定义
 * 注意：没有 userId！userId 从 Token 取，前端碰不到
 */
@Data
public class NoteCreateDTO {

    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;
}
