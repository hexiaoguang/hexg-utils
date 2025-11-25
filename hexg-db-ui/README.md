# hexg-db-utils

数据库辅助工具
![这是图片](hexg-db-utils.svg)

# 1、设计

整个系统以BeanAgent为中心，提供select，update，delete，insert等数据库适配功能。
在类上使用TableMapper注解，标志该类对应哪个表，
在域（Field）上使用ColmunMapper注解，标志该类域对应表的字段信息，其中name是Mapper的key，注意保持在本类中的唯一性，column是表的字段名，字段的数据类型根据Field的类型进行自适应。isId表示该字段是主键，一个类中最多有一个key

# 2、开发现状与现阶段显示

## 1）已实现

基本类型Field的自适应转化
select，update（强制需要主键），delete（需要主键），insert方法
query的实现
大量数据库的适配
提供了一个Marked接口的重写Agent的实现示例

## 2）现阶段限制

只支持基本类型

# 3、下一步计划和功能想法

创建Bean时的ID自动生成策略？ --》优先
支持复杂数据类型，运行转换时一类对多表 -》文件的支持
通过加入CanbeArchived(normal="",archive="",seqEnable=true)的注解，根据动作和status转换实现支持（Agent的另外一个实现）
支持JSON直接导入数据库（如果明确JSON对应的表和字段，在哪儿进行描叙？用一个导入策略对应一个Agent？Agent agnet=Agent.get(
Profile)）
支持多主键？
BeanAgent分离读写方法，可以实现读写权限控制
支持Method上的注解，ColumnMapper对读写进行分离

# 4、更新记录