package com.guanzhi.springbootinit.manager.file.domain;

import lombok.Data;

/**
 * @author fansp
 * @date 2025/4/21 21:08
 * @description 压缩图片信息
 */
@Data
public class CompressedImage {


    /**
     * 图片宽度
     */
    private int width;


    /**
     * 图片高度
     */
    private int height;

    /**
     * 图片格式
     */
    private String format;

    /**
     * 图片大小
     */
    private Long size;

    /**
     * 图片地址key
     */
    private String url;
}
