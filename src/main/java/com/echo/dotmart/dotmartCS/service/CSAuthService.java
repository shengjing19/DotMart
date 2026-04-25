package com.echo.dotmart.dotmartCS.service;

import com.echo.dotmart.dotmartCS.entity.CustomerServiceEntity;
import com.echo.dotmart.dotmartCS.repository.CSRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 客服认证服务层
 */
@Service
public class CSAuthService {

    @Autowired
    private CSRepository csRepository;

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> login(String workId, String password) {
        Optional<CustomerServiceEntity> optCS = csRepository.findByWorkIdAndPassword(workId, password);

        if (optCS.isPresent()) {
            CustomerServiceEntity cs = optCS.get();
            // 登录成功，将状态更新为 online
            csRepository.updateStatus(cs.getCsId(), "online");

            // 组装返回给前端的数据
            Map<String, Object> agentData = new HashMap<>();
            agentData.put("id", cs.getCsId());
            agentData.put("workId", cs.getWorkId());
            agentData.put("name", cs.getName());
            agentData.put("email", cs.getEmail());
            agentData.put("status", "online");

            return agentData;
        }
        return null; // 验证失败
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean logout(Long csId) {
        if (csId != null) {
            // 登出成功，将状态更新为 offline
            return csRepository.updateStatus(csId, "offline") > 0;
        }
        return false;
    }
}