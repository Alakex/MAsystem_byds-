package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.entity.DeliveryOrder;
import com.pharmacy.entity.DeliveryTrack;
import com.pharmacy.service.DeliveryOrderService;
import com.pharmacy.service.DeliveryTrackService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 配送管理: 库存调拨(type=1) / 配送(type=2)
 */
@RestController
@RequestMapping("/delivery")
public class DeliveryController {

    @Resource
    private DeliveryOrderService deliveryOrderService;
    @Resource
    private DeliveryTrackService deliveryTrackService;

    @GetMapping("/page")
    public Result<PageResult<DeliveryOrder>> page(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) Integer type,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) String kw,
                                                  @RequestParam(required = false) Long storeId) {
        return Result.ok(PageResult.of(deliveryOrderService.pageQuery(page, size, type, status, kw,
                DataScope.storeId(storeId))));
    }

    @GetMapping("/{id}")
    public Result<DeliveryOrder> detail(@PathVariable Long id) {
        DeliveryOrder order = deliveryOrderService.detail(id);
        if (order != null) {
            DataScope.checkStoreIn(order.getFromStoreId(), order.getToStoreId());
        }
        return Result.ok(order);
    }

    /** 查询配送在途轨迹 */
    @GetMapping("/track/{id}")
    public Result<List<DeliveryTrack>> track(@PathVariable Long id) {
        return Result.ok(deliveryTrackService.listByDelivery(id));
    }

    /** 追加一条在途轨迹(如运输中) */
    @PostMapping("/track/{id}")
    @RequireRole({"admin", "manager", "warehouse"})
    public Result<?> addTrack(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer status = body.get("status") == null ? 2 : Integer.valueOf(body.get("status").toString());
        String location = body.get("location") == null ? null : body.get("location").toString();
        String description = body.get("description") == null ? null : body.get("description").toString();
        deliveryTrackService.add(id, status, location, description);
        return Result.ok();
    }

    @PostMapping
    @RequireRole({"admin", "manager", "warehouse"})
    public Result<?> create(@RequestBody DeliveryOrder body) {
        if (!DataScope.isAdmin()) {
            // 门店/仓库角色只能维护自己作为来源的单据
            body.setFromStoreId(DataScope.currentStoreId());
        }
        deliveryOrderService.createOrder(body);
        return Result.ok();
    }

    /** 仓库发货: 创建调拨单并立即出库 */
    @PostMapping("/transferOut")
    @RequireRole({"admin", "manager", "warehouse"})
    public Result<DeliveryOrder> transferOut(@RequestBody DeliveryOrder body) {
        return Result.ok(deliveryOrderService.transferOut(body));
    }

    @PutMapping("/outbound/{id}")
    @RequireRole({"admin", "manager", "warehouse"})
    public Result<?> outbound(@PathVariable Long id) {
        DeliveryOrder order = deliveryOrderService.detail(id);
        DataScope.checkStoreIn(order.getFromStoreId(), order.getToStoreId());
        deliveryOrderService.outbound(id);
        return Result.ok();
    }

    @PutMapping("/receive/{id}")
    @RequireRole({"admin", "manager", "warehouse"})
    public Result<?> receive(@PathVariable Long id) {
        DeliveryOrder order = deliveryOrderService.detail(id);
        DataScope.checkStoreIn(order.getFromStoreId(), order.getToStoreId());
        deliveryOrderService.receive(id);
        return Result.ok();
    }

    @PutMapping("/cancel/{id}")
    @RequireRole({"admin", "manager", "warehouse"})
    public Result<?> cancel(@PathVariable Long id) {
        DeliveryOrder order = deliveryOrderService.detail(id);
        DataScope.checkStoreIn(order.getFromStoreId(), order.getToStoreId());
        deliveryOrderService.cancel(id);
        return Result.ok();
    }
}
