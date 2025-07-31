package com.guanzhi.springbootinit.manager.file.impl;

import cn.hutool.json.JSONUtil;
import com.guanzhi.springbootinit.common.ErrorCode;
import com.guanzhi.springbootinit.exception.BusinessException;
import com.guanzhi.springbootinit.manager.file.FileManager;
import com.guanzhi.springbootinit.manager.file.config.CosClientConfig;
import com.guanzhi.springbootinit.manager.file.domain.ImageInfo;
import com.guanzhi.springbootinit.manager.file.domain.PutObjectResult;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.*;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

@Component
public class CosManager implements FileManager {

    @Resource
    private CosClientConfig cosClientConfig;

    @Resource
    private COSClient cosClient;

    /**
     * 上传对象
     *
     * @param filepath 唯一键
     * @param file     文件
     */
    @Override
    public PutObjectResult putObject(String filepath, File file) {
        // 上传对象
        PutObjectRequest putObjectRequest = new PutObjectRequest(cosClientConfig.getBucket(), filepath,
                file);
        cosClient.putObject(putObjectRequest);
        return new PutObjectResult();
    }


    @Override
    public void putObjectByBytes(String filepath, byte[] bytes) throws Exception {
        // 上传对象
        PutObjectRequest putObjectRequest =
                new PutObjectRequest(
                        cosClientConfig.getBucket(),
                        filepath,
                        new ByteArrayInputStream(bytes),
                        new ObjectMetadata());
        cosClient.putObject(putObjectRequest);
    }

    @Override
    public void removeObject(String filepath) throws Exception {
        cosClient.deleteObject(cosClientConfig.getBucket(), filepath);
    }

    /**
     * 上传对象（附带图片信息）
     *
     * @param filepath 唯一键
     * @param file     文件
     */
    @Override
    public ImageInfo putPictureObject(String filepath, File file) {
        PutObjectRequest putObjectRequest = new PutObjectRequest(cosClientConfig.getBucket(), filepath,
                file);
        // 数据万象能力
        // 对图片进行处理（获取基本信息也被视作为一种处理）
//        PicOperations picOperations = new PicOperations();
        // 1 表示返回原图信息
//        picOperations.setIsPicInfo(1);
//        List<PicOperations.Rule> rules = new ArrayList<>();
        // 图片压缩（转成 webp 格式）
//        String webpKey = FileUtil.mainName(filepath) + ".webp";
//        PicOperations.Rule compressRule = new PicOperations.Rule();
//        compressRule.setRule("imageMogr2/format/webp");
//        compressRule.setBucket(cosClientConfig.getBucket());
//        compressRule.setFileId(webpKey);
//        rules.add(compressRule);
//        // 缩略图处理，仅对 > 20 KB 的图片生成缩略图
//        if (file.length() > 2 * 1024) {
//            PicOperations.Rule thumbnailRule = new PicOperations.Rule();
//            thumbnailRule.setBucket(cosClientConfig.getBucket());
//            String thumbnailKey = FileUtil.mainName(filepath) + "_thumbnail." + FileUtil.getSuffix(filepath);
//            thumbnailRule.setFileId(thumbnailKey);
//            // 缩放规则 /thumbnail/<Width>x<Height>>（如果大于原图宽高，则不处理）
//            thumbnailRule.setRule(String.format("imageMogr2/thumbnail/%sx%s>", 256, 256));
//            rules.add(thumbnailRule);
//        }
//        picOperations.setRules(rules);
        // 构造处理参数
//        putObjectRequest.setPicOperations(picOperations);
        com.qcloud.cos.model.PutObjectResult putObjectResult = cosClient.putObject(putObjectRequest);
        // 获取基本信息
//        com.qcloud.cos.model.ciModel.persistence.ImageInfo cosImageInfo = putObjectResult.getCiUploadResult().getOriginalInfo().getImageInfo();
//        ImageInfo imageInfo = new ImageInfo();
//        imageInfo.setWidth(cosImageInfo.getWidth());
//        imageInfo.setHeight(cosImageInfo.getHeight());
//        imageInfo.setFormat(cosImageInfo.getFormat());
//        imageInfo.setAve(getImageAve(filepath));
        // 获取压缩图片信息
//        ProcessResults processResults = putObjectResult.getCiUploadResult().getProcessResults();
//        List<CIObject> objectList = processResults.getObjectList();
//        CompressedImage compressImage;
//        if (CollUtil.isNotEmpty(objectList)) {
//            CIObject compressedCiObject = objectList.get(0);
//            // 封装压缩图返回结果
//            compressImage = new CompressedImage();
//            compressImage.setWidth(compressedCiObject.getWidth());
//            compressImage.setHeight(compressedCiObject.getHeight());
//            compressImage.setFormat(compressedCiObject.getFormat());
//            compressImage.setSize(compressedCiObject.getSize().longValue());
//            compressImage.setUrl(compressedCiObject.getKey());
//            imageInfo.setCompressImage(compressImage);
//            // 缩略图默认等于压缩图
//            CIObject thumbnailCiObject = compressedCiObject;
//            // 有生成缩略图，才得到缩略图
//            if (objectList.size() > 1) {
//                thumbnailCiObject = objectList.get(1);
//            }
//            // 封装缩略图返回
//            imageInfo.setThumbnailUrl(thumbnailCiObject.getKey());
//        }
//        return imageInfo;
        return new ImageInfo();
    }

    /**
     * 获取图片主色调
     *
     * @param filepath 文件 key
     * @return 图片主色调
     */
    public String getImageAve(String filepath) {
        // 创建获取请求
        GetObjectRequest getObj = new GetObjectRequest(cosClientConfig.getBucket(), filepath);
        // 设置处理规则为获取主色调
        String rule = "imageAve";
        getObj.putCustomQueryParameter(rule, null);
        // 获取对象
        COSObject cosObject = cosClient.getObject(getObj);
        // 读取内容并解析主色调信息
        COSObjectInputStream objectContent = cosObject.getObjectContent();
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            // 读取流内容
            byte[] buffer = new byte[1024];
            int length;
            while ((length = objectContent.read(buffer)) != -1) {
                result.write(buffer, 0, length);
            }
            // 将内容转为字符串
            String aveColor = result.toString("UTF-8");
            return JSONUtil.parseObj(aveColor).getStr("RGB");
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取图片主色调失败");
        }
    }


    @Override
    public String getPathPrefix() {
        return cosClientConfig.getUrlPrefix();
    }

    @Override
    public String getBucketName() {
        return cosClientConfig.getBucket();
    }
}
