package vn.edu.hcmuaf.fit.project.listener;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import vn.edu.hcmuaf.fit.project.config.AppConfig;
import vn.edu.hcmuaf.fit.project.dao.order.OrderDao;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Định kỳ hủy đơn đã xác nhận (CK/Ví) chưa thanh toán quá số ngày (theo {@code updated_at}, {@code order.payment.deadline.days}).
 */
@WebListener
public class OrderPaymentExpiryListener implements ServletContextListener {
    private volatile ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "order-payment-expiry");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(() -> {
            try {
                new OrderDao().expireOverdueAwaitingPayment(AppConfig.orderPaymentDeadlineDays());
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }, 2L, 30L, TimeUnit.MINUTES);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ScheduledExecutorService s = scheduler;
        if (s != null) {
            s.shutdown();
            scheduler = null;
        }
    }
}
