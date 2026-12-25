<p align="center">
	<a href="https://naccl.top/" target="_blank">
		<img src="./pic/BrandLogo.png" alt="NBlog logo" style="width: 200px; height: 200px">
	</a>
</p>
<p align="center">
<img src="https://img.shields.io/badge/JDK-25_LTS-ED8B00?logo=openjdk&logoColor=white" alt="JDK">
    <img src="https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot">
    <img src="https://img.shields.io/badge/Spring_Data_JPA-4.2.1-6DB33F?logo=spring&logoColor=white" alt="Spring Data JPA">
    <img src="https://img.shields.io/badge/MySQL-8.4_LTS-4479A1?logo=mysql&logoColor=white" alt="MySQL">
    <img src="https://img.shields.io/badge/Vue.js-3-4FC08D?logo=vuedotjs&logoColor=white" alt="Vue.js">
    <img src="https://img.shields.io/badge/License-MIT-blue" alt="License">
</p>

## 简介

Spring Boot + Vue「前后端分离 」博客系统

## 后端

1. 核心框架：[Spring Boot](https://github.com/spring-projects/spring-boot)
2. 安全框架：[Spring Security](https://github.com/spring-projects/spring-security)
3. Token：[jjwt](https://github.com/jwtk/jjwt)
4. 数据持久层：[Spring Data JPA](https://github.com/spring-projects/spring-data-jpa)
5. ORM 框架：[Hibernate ORM](https://github.com/hibernate/hibernate-orm)
6. 分页机制：[Spring Data Pageable](https://docs.spring.io/spring-data/commons/reference/)
7. NoSQL 缓存：[Redis](https://github.com/redis/redis)
8. Markdown 转 HTML：[commonmark-java](https://github.com/commonmark/commonmark-java)

邮件模板参考自 [Typecho-CommentToMail-Template](https://github.com/MisakaTAT/Typecho-CommentToMail-Template)

## 前端

核心框架：Vue3.x、Vue Router

### 后台 UI

[Element Plus UI](https://element-plus.org/en-US/component/descriptions)

### 前台 UI

[Semantic UI](https://semantic-ui.com/)：主要使用，页面布局样式，个人感觉挺好看的 UI 框架，比较适合前台界面的开发，语义化的 css，前一版博客系统使用过，可惜该框架 Vue 版的开发完成度不高，见 [Semantic UI Vue](https://semantic-ui-vue.github.io/#/)

[Element Plus UI](https://element-plus.org/en-US/component/descriptions)：部分使用，一些小组件，弥补了 Semantic UI 的不足，便于快速实现效果

文章排版：基于 [typo.css](https://github.com/sofish/typo.css) 修改



## 开发环境

1. 创建 MySQL 数据库`ynublog`，并执行`/blog-api/nblog.sql`初始化表数据
2. 修改配置信息`/blog-api/src/main/resources/application.yml`
3. 安装 Redis 并启动
4. 启动后端服务
5. 分别在`blog-cms`和`blog-view`目录下执行`npm install`安装依赖
6. 分别在`blog-cms`和`blog-view`目录下执行`npm run serve`启动前后台页面


## 隐藏功能

- 在前台访问`/login`路径登录后，可以以博主身份（带有博主标识）回复评论，且不需要填写昵称和邮箱即可提交
- 在 Markdown 中加入`<meting-js server="netease" type="song" id="歌曲id" theme="#25CCF7"></meting-js>` （注意以正文形式添加，而不是代码片段）可以在文章中添加 [APlayer](https://github.com/DIYgod/APlayer) 音乐播放器，`netease`为网易云音乐，其它配置及具体用法参考 [MetingJS](https://github.com/metowolf/MetingJS)
- 提供了两种隐藏文字效果：在 Markdown 中使用`@@`包住文字，文字会被渲染成“黑幕”效果，鼠标悬浮在上面时才会显示；使用`%%`包住文字，文字会被“蓝色覆盖层”遮盖，只有鼠标选中状态才会反色显示。例如：`@@隐藏文字@@`，`%%隐藏文字%%`

## LICENSE

## Thanks

感谢上面提到的每个开源项目
