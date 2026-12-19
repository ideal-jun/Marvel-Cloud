package org.dromara.system.service;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.system.api.DictApi;
import org.dromara.system.api.domain.vo.SysDictDataVo;
import org.dromara.system.api.domain.vo.SysDictTypeVo;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 字典服务
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
public class DictionaryLookupService implements DictApi {

    private final ISysDictTypeService sysDictTypeService;

    /**
     * remote根据字典类型查询字典
     *
     * @param dictType 字典类型
     * @return SysDictTypeVo
     * @see org.dromara.system.domain.convert.SysDictTypeVoConvert
     */
    @Override
    public R<SysDictTypeVo> selectDictTypeByType(String dictType) {
        SysDictTypeVo vo = sysDictTypeService.selectDictTypeByType(dictType);
        return R.data(vo);
    }

    /**
     * remote根据字典类型查询字典数据
     *
     * @param dictType 字典类型
     * @return 字典数据集合信息
     * @see org.dromara.system.domain.convert.SysDictDataVoConvert
     */
    @Override
    public R<List<SysDictDataVo>> selectDictDataByType(String dictType) {
        List<SysDictDataVo> list = sysDictTypeService.selectDictDataByType(dictType);
        return R.data(list);
    }

}
