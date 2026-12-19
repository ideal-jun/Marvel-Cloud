package org.dromara.resource.service;

import cn.hutool.core.convert.Convert;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.resource.api.FileApi;
import org.dromara.resource.domain.vo.SysOssVo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 文件请求处理
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
public class FileLookupService implements FileApi {

    private final ISysOssService sysOssService;

    @Override
    public R<Map<Long, String>> selectByIds(String ossIds) {
        List<SysOssVo> files = sysOssService.listByIds(StringUtils.splitTo(ossIds, Convert::toLong));
        return R.data(StreamUtils.toMap(files, SysOssVo::getOssId, SysOssVo::getUrl));
    }
}
