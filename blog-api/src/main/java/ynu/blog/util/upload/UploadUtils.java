package ynu.blog.util.upload;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ynu.blog.constant.UploadConstants;
import ynu.blog.exception.BadRequestException;
import ynu.blog.util.upload.channel.ChannelFactory;
import ynu.blog.util.upload.channel.FileUploadChannel;

/**
 * 图片下载保存工具类
 *
 * @date 2026-12-25
 */
@Component
@DependsOn("springContextUtils")
public class UploadUtils {

    private final RestClient restClient;

    private final FileUploadChannel uploadChannel;

    public UploadUtils(
            @Qualifier("restClient") RestClient restClient,
            @Value("${upload.channel}") String channelName) {
        this.restClient = restClient;
        this.uploadChannel = ChannelFactory.getChannel(channelName);
    }

    /**
     * 图片资源
     */
    @Data
    @AllArgsConstructor
    public static class ImageResource {

        /**
         * 图片二进制数据
         */
        private byte[] data;

        /**
         * 图片类型
         */
        private String type;
    }

    /**
     * 通过指定方式存储图片
     *
     * @param image 需要保存的图片
     * @return 图片访问地址
     * @throws Exception 图片上传异常
     */
    public String upload(ImageResource image) throws Exception {
        return uploadChannel.upload(image);
    }

    /**
     * 从网络获取图片数据
     *
     * @param url 图片URL
     * @return 图片资源
     */
    public ImageResource getImageByRequest(String url) {
        ResponseEntity<byte[]> response = restClient.get()
                .uri(url)
                .accept(MediaType.parseMediaType("image/*"))
                .retrieve()
                .toEntity(byte[].class);

        MediaType contentType = response.getHeaders().getContentType();

        if (contentType == null
                || !UploadConstants.IMAGE.equalsIgnoreCase(
                        contentType.getType())) {
            throw new BadRequestException("响应内容不是图片类型");
        }

        byte[] data = response.getBody();

        if (data == null || data.length == 0) {
            throw new BadRequestException("图片数据不能为空");
        }

        return new ImageResource(data, contentType.getSubtype());
    }
}