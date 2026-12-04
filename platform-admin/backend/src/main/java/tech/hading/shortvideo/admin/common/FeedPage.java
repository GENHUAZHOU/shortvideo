package tech.hading.shortvideo.admin.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 信息流分页响应结构：list + page + hasMore，供移动端首页视频流使用。
 */
@Data
public class FeedPage<T> implements Serializable {

    private List<T> list;
    private long page;
    private boolean hasMore;

    public static <T> FeedPage<T> of(List<T> list, long page, boolean hasMore) {
        FeedPage<T> result = new FeedPage<>();
        result.setList(list);
        result.setPage(page);
        result.setHasMore(hasMore);
        return result;
    }
}
