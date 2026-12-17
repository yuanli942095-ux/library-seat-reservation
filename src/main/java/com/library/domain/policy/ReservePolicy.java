package com.library.domain.policy;

/**
 * 一条预约准入规则。换一条规则只增加一个实现，预约服务按顺序调用。
 */
public interface ReservePolicy {

    void check(ReserveFacts facts);
}
