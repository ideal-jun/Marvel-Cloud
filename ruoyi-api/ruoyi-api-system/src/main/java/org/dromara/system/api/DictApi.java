package org.dromara.system.api;

import org.dromara.common.core.domain.R;
import org.dromara.system.api.domain.vo.SysDictDataVo;
import org.dromara.system.api.domain.vo.SysDictTypeVo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;

/**
 * 字典服务
 *
 * @author Lion Li
 */
@HttpExchange
public interface DictApi {

    /**
     * 根据字典类型查询信息
     *
     * @param dictType 字典类型
     * @return 字典类型
     */
    @PostExchange("/dict/type/byType")
    R<SysDictTypeVo> selectDictTypeByType(@RequestBody String dictType);

    /**
     * 根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据集合信息
     */
    @GetExchange("/dict/data/type/{dictType}")
    R<List<SysDictDataVo>> selectDictDataByType(@PathVariable("dictType") String dictType);

}
