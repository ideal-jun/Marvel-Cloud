package com.marvel.resource.service;

import cn.hutool.core.convert.Convert;
import lombok.RequiredArgsConstructor;
import com.marvel.common.core.domain.R;
import com.marvel.common.core.utils.StreamUtils;
import com.marvel.common.core.utils.StringUtils;
import com.marvel.resource.api.FileApi;
import com.marvel.resource.domain.vo.SysOssVo;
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
