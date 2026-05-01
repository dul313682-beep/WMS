package com.example.wms.service;

import com.example.wms.dao.GoodsDao;
import com.example.wms.dao.InboundDao;
import com.example.wms.dao.OutboundDao;
import com.example.wms.dao.StatisticsDao;
import com.example.wms.dao.UserDao;
import com.example.wms.dao.WarehouseDao;
import com.example.wms.vo.DashboardVO;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class StatisticsService {

    private final UserDao userDao;
    private final GoodsDao goodsDao;
    private final WarehouseDao warehouseDao;
    private final InboundDao inboundDao;
    private final OutboundDao outboundDao;
    private final StatisticsDao statisticsDao;

    public StatisticsService(UserDao userDao, GoodsDao goodsDao, WarehouseDao warehouseDao,
                             InboundDao inboundDao, OutboundDao outboundDao, StatisticsDao statisticsDao) {
        this.userDao = userDao;
        this.goodsDao = goodsDao;
        this.warehouseDao = warehouseDao;
        this.inboundDao = inboundDao;
        this.outboundDao = outboundDao;
        this.statisticsDao = statisticsDao;
    }

    public DashboardVO dashboard() {
        DashboardVO dashboardVO = new DashboardVO();
        dashboardVO.setUserCount(userDao.totalCount());
        dashboardVO.setGoodsCount(goodsDao.totalCount());
        dashboardVO.setWarehouseCount(warehouseDao.totalCount());
        dashboardVO.setWarningCount(goodsDao.warningCount());
        dashboardVO.setTotalStock(goodsDao.totalStock());
        dashboardVO.setInboundAmount(inboundDao.totalAmount());
        dashboardVO.setOutboundAmount(outboundDao.totalAmount());
        return dashboardVO;
    }

    public Map<String, Object> statisticsData() {
        Map<String, Object> map = new HashMap<>();
        map.put("inboundTrend", inboundDao.inboundTrend());
        map.put("outboundTrend", outboundDao.outboundTrend());
        map.put("stockPie", statisticsDao.stockCategoryPie());
        map.put("warningGoods", goodsDao.listWarningGoods());
        return map;
    }
}
