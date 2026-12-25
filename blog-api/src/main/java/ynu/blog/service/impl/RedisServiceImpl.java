package ynu.blog.service.impl;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import ynu.blog.model.vo.BlogInfo;
import ynu.blog.model.vo.PageResult;
import ynu.blog.service.RedisService;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class RedisServiceImpl implements RedisService {
    private final RedisTemplate<String, Object> redis;
    private final JsonMapper mapper;

    public RedisServiceImpl(@Qualifier("jsonRedisTemplate") RedisTemplate<String, Object> redis,
                            JsonMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    @Override
    public PageResult<BlogInfo> getBlogInfoPageResultByHash(String hash, Integer pageNum) {
        Object value = getValueByHashKey(hash, pageNum);
        return value == null ? null : mapper.convertValue(value, new TypeReference<PageResult<BlogInfo>>() {});
    }

    @Override
    public void saveKVToHash(String hash, Object key, Object value) {
        redis.opsForHash().put(hash, String.valueOf(key), value);
    }

    @Override
    public void saveKVToHashIfAbsent(String hash, Object key, Object value) {
        redis.opsForHash().putIfAbsent(hash, String.valueOf(key), value);
    }

    @Override
    public void saveMapToHash(String hash, Map<?, ?> map) {
        Map<String, Object> entries = new LinkedHashMap<>();
        map.forEach((k, v) -> entries.put(String.valueOf(k), v));
        if (!entries.isEmpty()) redis.opsForHash().putAll(hash, entries);
    }

    @Override
    public Map<String, Object> getMapByHash(String hash) {
        Map<String, Object> result = new LinkedHashMap<>();
        redis.opsForHash().entries(hash).forEach((k, v) -> result.put(String.valueOf(k), v));
        return result;
    }

    @Override
    public Object getValueByHashKey(String hash, Object key) {
        return redis.opsForHash().get(hash, String.valueOf(key));
    }

    @Override
    public void incrementByHashKey(String hash, Object key, int increment) {
        redis.opsForHash().increment(hash, String.valueOf(key), (long) increment);
    }

    @Override
    public void deleteByHashKey(String hash, Object key) {
        redis.opsForHash().delete(hash, String.valueOf(key));
    }

    @Override
    public <T> List<T> getListByValue(String key, Class<T> elementType) {
        Object value = redis.opsForValue().get(key);
        return value == null ? null : mapper.convertValue(value,
                mapper.getTypeFactory().constructCollectionType(List.class, elementType));
    }

    @Override
    public <T> void saveListToValue(String key, List<T> list) {
        redis.opsForValue().set(key, list);
    }

    @Override
    public <T> Map<String, T> getMapByValue(String key, Class<T> valueType) {
        Object value = redis.opsForValue().get(key);
        return value == null ? null : mapper.convertValue(value,
                mapper.getTypeFactory().constructMapType(Map.class, String.class, valueType));
    }

    @Override
    public <T> void saveMapToValue(String key, Map<String, T> map) {
        redis.opsForValue().set(key, map);
    }

    @Override
    public <T> T getObjectByValue(String key, Class<T> type) {
        Object value = redis.opsForValue().get(key);
        return value == null ? null : mapper.convertValue(value, type);
    }

    @Override
    public <T> T getObjectByValue(String key, TypeReference<T> type) {
        Object value = redis.opsForValue().get(key);
        return value == null ? null : mapper.convertValue(value, type);
    }

    @Override
    public void saveObjectToValue(String key, Object object) {
        redis.opsForValue().set(key, object);
    }

    @Override
    public void incrementByKey(String key, int increment) {
        redis.opsForValue().increment(key, (long) increment);
    }

    @Override
    public void saveValueToSet(String key, Object value) {
        redis.opsForSet().add(key, value);
    }

    @Override
    public int countBySet(String key) {
        Long size = redis.opsForSet().size(key);
        return size == null ? 0 : Math.toIntExact(size);
    }

    @Override
    public void deleteValueBySet(String key, Object value) {
        redis.opsForSet().remove(key, value);
    }

    @Override
    public boolean hasValueInSet(String key, Object value) {
        return Boolean.TRUE.equals(redis.opsForSet().isMember(key, value));
    }

    @Override
    public void deleteCacheByKey(String key) {
        redis.delete(key);
    }

    @Override
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redis.hasKey(key));
    }

    @Override
    public void expire(String key, long time) {
        redis.expire(key, time, TimeUnit.SECONDS);
    }
}
