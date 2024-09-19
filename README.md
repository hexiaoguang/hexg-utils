# hexg-utils
一套简易辅助工具
![这是图片](hexg-utils.svg)

# 1)  数据库Bean适配器hexg-db-utils
    设计于用于提供数据库提供Bean和数据库直接的适配功能，提供基本的增删查改，查询功能。  
    目前实现了通过对实体类进行注解，可以实现自动数据库匹配，自动创建表等功能。

# 2）图形基础适配hexg-ui-utils
    基于JavaFX提供Bean和Bean列表的图形化显示功能
    使用注解提供了Table，和TreeTable，Pane三种基本模型
    在继续添加修改中
    后续计划支持通过JSON数据绘制UI
# 3）网络Servlet适配器hexg-servlet
    提供Servlet的路由支持和权限控制模块
# 4）数据库操作图形界面hexg-db-ui
    计划实现一个基本的数据库管理界面示例
# 5）Bean服务
    通过注解和hexg-servlet实现Bean的自动Web服务提供
    支持默认Get，Add，List等服务，提供服务器管理（默认Jetty）
# 6）Bean管理端
    计划实现一个基本的Servlet管理界面示例