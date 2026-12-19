package org.dromara.system.api;

import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.Collection;
import java.util.Map;

/**
 * 岗位服务
 *
 * @author Lion Li
 */
@HttpExchange
public interface PostApi {

    /**
     * 根据岗位 ID 列表查询岗位名称映射关系
     *
     * @param postIds 岗位 ID 列表
     * @return Map，其中 key 为岗位 ID，value 为对应的岗位名称
     */
    @PostExchange("/post/selectPostNamesByIds")
    R<Map<Long, String>> selectPostNamesByIds(@RequestBody Collection<Long> postIds);

}
