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

## Idea 参考

参考学习[Naccl](https://github.com/Naccl/NBlog)的博客系统

大一上《编程能力提升》课时，和组员一起开发了一个类似社交媒体的网站，一直想做自己的博客网站，大三了，《中级实训》课期末任务，自选题，遇到了这个项目，实现了一直以来的梦想，充分学习到了，原来可以不通过编辑 ` HTML ` 来进行个人博客的更新。(我在2022年的时候，跟着康文昌老师初学静态网页开发，还没有数据库，前后端分离开发的知识，现在大三了，所学的知识能够支撑我来完成这个不再需要修改`HTML`就能更新墨博客的Blog系统了)

原作者使用较老版本的SpringBoot，原持久化框架选用 `Mybatis`，目前，我对后端业务进行了版本迭代和技术选型的重构，使用了较新的 `SpringBoot 4.2.0` 以及 `JPA` 持久框架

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

1. 后台 UI

[Element Plus UI](https://element-plus.org/en-US/component/descriptions)

2. 前台 UI

[Semantic UI](https://semantic-ui.com/)：主要使用，页面布局样式，个人感觉挺好看的 UI 框架，比较适合前台界面的开发，语义化的 css，前一版博客系统使用过，可惜该框架 Vue 版的开发完成度不高，见 [Semantic UI Vue](https://semantic-ui-vue.github.io/#/)

[Element Plus UI](https://element-plus.org/en-US/component/descriptions)：部分使用，一些小组件，弥补了 Semantic UI 的不足，便于快速实现效果

文章排版：基于 [typo.css](https://github.com/sofish/typo.css) 修改



## LICENSE
[MIT](./LICENSE)

## Thanks

感谢上面提到的每个开源项目
