package cn.feizhu.aimarket.constant;

import java.io.File;

public interface FileConstant {

    String BASE_DIR = System.getProperty("user.dir");

    /**
     * 在项目根目录下新建 tmp文件夹来存放文件
     */
    String FILE_SAVE_DIR = System.getProperty("user.dir") + File.separator + "tmp" ;

}
