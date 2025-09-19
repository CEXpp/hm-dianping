package com.hmdp.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.hmdp.utils.RedisConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public List<ShopType> queryList() {
        //查找redis
        String listJson = stringRedisTemplate.opsForValue().get(RedisConstants.CACHE_LIST_KEY);
        //存在,直接返回
        if (StrUtil.isNotBlank(listJson)) {
            List<ShopType> list = JSONUtil.toList(listJson,ShopType.class);
            return list;
        }
        //不存在,查找mysql
        List<ShopType> list = query().orderByAsc("sort").list();
        //存在,存入redis
        String stringList = JSONUtil.toJsonStr(list);
        stringRedisTemplate.opsForValue().set(RedisConstants.CACHE_LIST_KEY,stringList);

        //返回
        return list;
    }
}
