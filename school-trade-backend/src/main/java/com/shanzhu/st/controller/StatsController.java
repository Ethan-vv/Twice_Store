package com.shanzhu.st.controller;

import com.shanzhu.st.enums.ErrorMsg;
import com.shanzhu.st.service.StatsService;
import com.shanzhu.st.vo.R;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

@CrossOrigin
@RestController
@RequestMapping("/stats")
public class StatsController {

    @Resource
    private StatsService statsService;

    @GetMapping("/dashboard")
    public R getDashboardStats(HttpSession session) {
        // 检查管理员登录状态
        if (session.getAttribute("admin") == null) {
            return R.fail(ErrorMsg.COOKIE_ERROR);
        }

        return R.success(statsService.getDashboardStats());
    }

    @GetMapping("/recent-transactions")
    public R getRecentTransactionData(HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return R.fail(ErrorMsg.COOKIE_ERROR);
        }

        return R.success(statsService.getRecentTransactionData());
    }

    @GetMapping("/category-stats")
    public R getCategoryStats(HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return R.fail(ErrorMsg.COOKIE_ERROR);
        }

        return R.success(statsService.getCategoryStats());
    }
}