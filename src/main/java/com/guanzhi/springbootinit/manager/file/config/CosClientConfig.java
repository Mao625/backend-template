package com.guanzhi.springbootinit.manager.file.config;

import com.guanzhi.springbootinit.manager.file.domain.ClientProperty;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.region.Region;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "file.cos.client")
@Data
public class CosClientConfig extends ClientProperty {

    @Bean
    public COSClient cosClient() {
        // 初始化用户身份信息(secretId, secretKey)  
        COSCredentials cred = new BasicCOSCredentials(getAccessKey(), getSecretKey());
        // 设置bucket的区域, COS地域的简称请参照 https://www.qcloud.com/document/product/436/6224  
        ClientConfig clientConfig = new ClientConfig(new Region(getRegion()));
        // 生成cos客户端  
        return new COSClient(cred, clientConfig);
    }
}
