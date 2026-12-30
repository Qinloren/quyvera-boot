package com.zeeyeh.quyvera.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.mapper.PluginMapper;
import com.zeeyeh.quyvera.model.domain.Plugin;
import com.zeeyeh.quyvera.service.PluginService;
import org.springframework.stereotype.Service;

/**
 * 插件表 Service服务接口实现
 * @author Qinloren
 * @date  2026-12-30 13:59:07
 */
@Service
public class PluginServiceImpl extends ServiceImpl<PluginMapper, Plugin> implements PluginService {

}
