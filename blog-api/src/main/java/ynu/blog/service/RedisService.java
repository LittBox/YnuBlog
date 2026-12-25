package ynu.blog.service;

import tools.jackson.core.type.TypeReference;

import ynu.blog.model.vo.BlogInfo;
import ynu.blog.model.vo.PageResult;

import java.util.List;
import java.util.Map;

/**
 * Redis缓存服务
 *
 * @date 2026-12-25
 */
public interface RedisService {

    // ==================== Hash操作 ====================

    PageResult<BlogInfo> getBlogInfoPageResultByHash(
            String hash, Integer pageNum);

    void saveKVToHash(String hash, Object key, Object value);

    void saveKVToHashIfAbsent(String hash, Object key, Object value);

    void saveMapToHash(String hash, Map<?, ?> map);

    Map<String, Object> getMapByHash(String hash);

    Object getValueByHashKey(String hash, Object key);

    void incrementByHashKey(String hash, Object key, int increment);

    void deleteByHashKey(String hash, Object key);

    // ==================== List操作 ====================

    <T> List<T> getListByValue(String key, Class<T> elementType);

    <T> void saveListToValue(String key, List<T> list);

    // ==================== Map操作 ====================

    <T> Map<String, T> getMapByValue(String key, Class<T> valueType);

    <T> void saveMapToValue(String key, Map<String, T> map);

    // ==================== Object操作 ====================

    <T> T getObjectByValue(String key, Class<T> type);

    <T> T getObjectByValue(String key, TypeReference<T> type);

    void saveObjectToValue(String key, Object object);

    void incrementByKey(String key, int increment);

    // ==================== Set操作 ====================

    void saveValueToSet(String key, Object value);

    int countBySet(String key);

    void deleteValueBySet(String key, Object value);

    boolean hasValueInSet(String key, Object value);

    // ==================== Key操作 ====================

    void deleteCacheByKey(String key);

    boolean hasKey(String key);

    void expire(String key, long time);


}