package com.minimes.inventory.config;

import com.minimes.inventory.policy.FefoPickPolicy;
import com.minimes.inventory.policy.FifoPickPolicy;
import com.minimes.inventory.policy.MaterialPickPolicies;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** 원료 LOT 선택 정책 조립, 정책을 추가하면 여기에 등록 */
@Configuration(proxyBeanMethods = false)
@Import({FifoPickPolicy.class, FefoPickPolicy.class, MaterialPickPolicies.class})
public class MaterialPickPolicyConfig {}
