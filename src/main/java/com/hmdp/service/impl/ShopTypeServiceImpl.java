package com.hmdp.service.impl;

import cn.hutool.json.JSONUtil;
import com.hmdp.entity.Shop;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.utils.CacheClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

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

    public static final String SHOP_TYPE_LIST_KEY = "shopType:list:";

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public List<ShopType> queryTypeList() {
        // 1. 查询缓存是否存在
        List<String> jsonList = stringRedisTemplate.opsForList().range(SHOP_TYPE_LIST_KEY,0,-1);
        // 2. 存在返回缓存数据
        if(jsonList != null && !jsonList.isEmpty()){
            return jsonList.stream()
                    .map(json -> JSONUtil.toBean(json, ShopType.class))
                    .collect(Collectors.toList());
        }
        // 3. 不存在查询数据库
        List<ShopType> typeList = query().orderByAsc("sort").list();
        // 4. 存在写入缓存，返回数据
        if(!typeList.isEmpty()){
            List<String> list = typeList.stream()
                    .map(JSONUtil::toJsonStr)
                    .collect(Collectors.toList());
            stringRedisTemplate.opsForList().rightPushAll(SHOP_TYPE_LIST_KEY, list);
        }
        // 5. 不存在查找失败，返回错误信息
        return typeList;
    }
}
