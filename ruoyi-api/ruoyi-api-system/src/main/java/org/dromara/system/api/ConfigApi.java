package org.dromara.system.api;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import org.dromara.common.core.domain.R;
import org.dromara.common.json.utils.JsonUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 配置服务
 *
 * @author Michelle.Chung
 */
@HttpExchange
public interface ConfigApi {

    default boolean selectRegisterEnabled() {
        return Boolean.TRUE.equals(getConfigBool("sys.account.registerUser"));
    }

    /**
     * 根据参数 key 获取参数值
     *
     * @param configKey 参数 key
     * @return 参数值
     */
    @GetExchange("/config/configKey/{configKey}")
    R<String> getConfigValue(@PathVariable("configKey") String configKey);

    /**
     * 根据参数 key 获取布尔值
     *
     * @param configKey 参数 key
     * @return Boolean 值
     */
    default Boolean getConfigBool(String configKey) {
        return Convert.toBool(getConfigValue(configKey).checkedData());
    }

    /**
     * 根据参数 key 获取整数值
     *
     * @param configKey 参数 key
     * @return Integer 值
     */
    default Integer getConfigInt(String configKey) {
        return Convert.toInt(getConfigValue(configKey).checkedData());
    }

    /**
     * 根据参数 key 获取长整型值
     *
     * @param configKey 参数 key
     * @return Long 值
     */
    default Long getConfigLong(String configKey) {
        return Convert.toLong(getConfigValue(configKey).checkedData());
    }

    /**
     * 根据参数 key 获取 BigDecimal 值
     *
     * @param configKey 参数 key
     * @return BigDecimal 值
     */
    default BigDecimal getConfigDecimal(String configKey) {
        return Convert.toBigDecimal(getConfigValue(configKey).checkedData());
    }

    /**
     * 根据参数 key 获取 Map 类型的配置
     *
     * @param configKey 参数 key
     * @return Dict 对象，如果配置为空或无法解析，返回空 Dict
     */
    default Dict getConfigMap(String configKey) {
        return JsonUtils.parseMap(getConfigValue(configKey).checkedData());
    }

    /**
     * 根据参数 key 获取 Map 类型的配置列表
     *
     * @param configKey 参数 key
     * @return Dict 列表，如果配置为空或无法解析，返回空列表
     */
    default List<Dict> getConfigArrayMap(String configKey) {
        return JsonUtils.parseArrayMap(getConfigValue(configKey).checkedData());
    }

    /**
     * 根据参数 key 获取指定类型的配置对象
     *
     * @param configKey 参数 key
     * @param clazz     目标对象类型
     * @param <T>       目标对象泛型
     * @return 对象实例，如果配置为空或无法解析，返回 null
     */
    default <T> T getConfigObject(String configKey, Class<T> clazz) {
        return JsonUtils.parseObject(getConfigValue(configKey).checkedData(), clazz);
    }

    /**
     * 根据参数 key 获取指定类型的配置列表
     *
     * @param configKey 参数 key
     * @param clazz     目标元素类型
     * @param <T>       元素类型泛型
     * @return 指定类型列表，如果配置为空或无法解析，返回空列表
     */
    default <T> List<T> getConfigArray(String configKey, Class<T> clazz) {
        return JsonUtils.parseArray(getConfigValue(configKey).checkedData(), clazz);
    }

}
