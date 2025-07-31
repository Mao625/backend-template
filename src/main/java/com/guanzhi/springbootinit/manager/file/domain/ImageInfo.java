package com.guanzhi.springbootinit.manager.file.domain;

import lombok.Data;

@Data
public class ImageInfo {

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
     * 压缩图片对象（非必填）
     */
    private CompressedImage compressImage;

    /**
     * 缩略图（非必填）
     */
    private String thumbnailUrl;

    /**
     * 图片主色调
     */
    private String ave;
}
