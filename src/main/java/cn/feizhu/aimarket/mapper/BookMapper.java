package cn.feizhu.aimarket.mapper;

import cn.feizhu.aimarket.model.domain.Book;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author wsdsb
* @description 针对表【book】的数据库操作Mapper
* @createDate 2025-10-12 13:03:42
* @Entity cn.feizhu.aimarket.model.domain.Book
*/
public interface BookMapper extends BaseMapper<Book> {

    List<Book> loadBooks(Long appId, long userId);
}




