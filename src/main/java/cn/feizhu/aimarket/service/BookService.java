package cn.feizhu.aimarket.service;

import cn.feizhu.aimarket.model.domain.Book;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author wsdsb
* @description 针对表【book】的数据库操作Service
* @createDate 2025-10-12 13:03:42
*/
public interface BookService extends IService<Book> {

    void updateBookDownloadCount(String filePath);
}
