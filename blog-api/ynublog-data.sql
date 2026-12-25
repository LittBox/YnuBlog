SET NAMES utf8mb4;

START TRANSACTION;

INSERT INTO `about` (`id`, `name_en`, `name_zh`, `value`)
SELECT 1, 'title', '标题', '关于帅气的 Naccl'
WHERE NOT EXISTS (SELECT 1 FROM `about` WHERE `id` = 1);

INSERT INTO `about` (`id`, `name_en`, `name_zh`, `value`)
SELECT 2, 'musicId', '网易云歌曲ID', '423015580'
WHERE NOT EXISTS (SELECT 1 FROM `about` WHERE `id` = 2);

INSERT INTO `about` (`id`, `name_en`, `name_zh`, `value`)
SELECT 3, 'content', '正文Markdown', ''
WHERE NOT EXISTS (SELECT 1 FROM `about` WHERE `id` = 3);

INSERT INTO `about` (`id`, `name_en`, `name_zh`, `value`)
SELECT 4, 'commentEnabled', '评论开关', 'true'
WHERE NOT EXISTS (SELECT 1 FROM `about` WHERE `id` = 4);

INSERT INTO `schedule_job` (`job_id`, `bean_name`, `method_name`, `params`, `cron`, `status`, `remark`, `create_time`)
SELECT 
    1,
    'redisSyncScheduleTask',
    'syncBlogViewsToDatabase',
    '',
    '0 0 1 * * ?',
    1,
    '每天凌晨一点，从Redis将博客浏览量同步到数据库',
    '2020-11-17 23:45:42'

WHERE NOT EXISTS (SELECT 1 FROM `schedule_job` WHERE `job_id` = 1);

INSERT INTO `schedule_job` (`job_id`, `bean_name`, `method_name`, `params`, `cron`, `status`, `remark`, `create_time`)
SELECT 
    2,
    'visitorSyncScheduleTask',
    'syncVisitInfoToDatabase',
    '',
    '0 0 0 * * ?',
    1,
    '清空当天Redis访客标识，记录当天的PV和UV，更新当天所有访客的PV和最后访问时间，更新城市新增访客UV数',
    '2021-02-05 08:14:28'

WHERE NOT EXISTS (SELECT 1 FROM `schedule_job` WHERE `job_id` = 2);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 1, 'blogName', '博客名称', 'Ynu''s Blog', 1
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 1);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 2, 'webTitleSuffix', '网页标题后缀', ' - Ynu''s Blog', 1
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 2);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 3, 'footerImgTitle', '页脚图片标题', '手机看本站', 1
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 3);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 4, 'footerImgUrl', '页脚图片路径', '/img/qr.png', 1
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 4);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 5, 'copyright', 'Copyright', '{"title":"Copyright © 2026 - 2026","siteName":"Ynu''s Blog"}', 1
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 5);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 6, 'beian', 'ICP备案号', '', 1
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 6);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 7, 'reward', '赞赏码', '/img/reward.jpg', 1
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 7);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 8, 'commentAdminFlag', '博主评论标识', '咕咕', 1
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 8);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 9, 'playlistServer', '播放器平台', 'netease', 1
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 9);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 10, 'playlistId', '播放器歌单', '3071528549', 1
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 10);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 11, 'avatar', '头像', '/img/avatar.jpg', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 11);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 12, 'name', '昵称', 'Naccl', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 12);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 13, 'rollText', '滚动个签', '"云鹤当归天，天不迎我妙木仙；","游龙当归海，海不迎我自来也。"', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 13);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 14, 'github', 'GitHub', 'https://github.com/Naccl', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 14);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 15, 'telegram', 'Telegram', 'https://t.me/NacclOfficial', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 15);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 16, 'qq', 'QQ', 'http://sighttp.qq.com/authd?IDKEY=', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 16);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 17, 'bilibili', 'bilibili', 'https://space.bilibili.com/', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 17);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 18, 'netease', '网易云音乐', 'https://music.163.com/#/user/home?id=', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 18);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 19, 'email', 'email', 'mailto:you@example.com', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 19);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 20, 'favorite', '自定义', '{"title":"最喜欢的动漫 📺","content":"异度侵入、春物语、NO GAME NO LIFE、实力至上主义的教室、辉夜大小姐、青春猪头少年不会梦到兔女郎学姐、路人女主、Re0、魔禁、超炮、俺妹、在下坂本、散华礼弥、OVERLORD、慎勇、人渣的本愿、白色相簿2、死亡笔记、DARLING in the FRANXX、鬼灭之刃"}', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 20);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 21, 'favorite', '自定义', '{"title":"最喜欢我的女孩子们 🤤","content":"芙兰达、土间埋、食蜂操祈、佐天泪爷、樱岛麻衣、桐崎千棘、02、亚丝娜、高坂桐乃、五更琉璃、安乐冈花火、一色彩羽、英梨梨、珈百璃、时崎狂三、可儿那由多、和泉纱雾、早坂爱"}', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 21);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 22, 'favorite', '自定义', '{"title":"最喜欢玩的游戏 🎮","content":"Stellaris、巫师、GTA、荒野大镖客、刺客信条、魔兽争霸、LOL、PUBG"}', 2
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 22);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 23, 'badge', '徽标', '{"title":"本博客已开源于 GitHub","url":"https://github.com/Naccl/NBlog","subject":"NBlog","value":"Open Source","color":"brightgreen"}', 3
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 23);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 24, 'badge', '徽标', '{"title":"由 Spring Boot 强力驱动","url":"https://spring.io/projects/spring-boot/","subject":"Powered","value":"Spring Boot","color":"blue"}', 3
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 24);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 25, 'badge', '徽标', '{"title":"Vue.js 客户端渲染","url":"https://cn.vuejs.org/","subject":"SPA","value":"Vue.js","color":"brightgreen"}', 3
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 25);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 26, 'badge', '徽标', '{"title":"UI 框架 Semantic-UI","url":"https://semantic-ui.com/","subject":"UI","value":"Semantic-UI","color":"semantic-ui"}', 3
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 26);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 27, 'badge', '徽标', '{"title":"阿里云提供服务器及域名相关服务","url":"https://www.aliyun.com/","subject":"VPS & DNS","value":"Aliyun","color":"blueviolet"}', 3
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 27);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 28, 'badge', '徽标', '{"title":"静态资源托管于 GitHub","url":"https://github.com/","subject":"OSS","value":"GitHub","color":"github"}', 3
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 28);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 29, 'badge', '徽标', '{"title":"jsDelivr 加速静态资源","url":"https://www.jsdelivr.com/","subject":"CDN","value":"jsDelivr","color":"orange"}', 3
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 29);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 30, 'badge', '徽标', '{"color":"lightgray","subject":"CC","title":"本站点采用 CC BY 4.0 国际许可协议进行许可","url":"https://creativecommons.org/licenses/by/4.0/","value":"BY 4.0"}', 3
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 30);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 31, 'friendContent', '友链页面信息', '随机排序，不分先后。欢迎交换友链~(￣▽￣)~*

* 昵称：Ynu
* 一句话：游龙当归海，海不迎我自来也。
* 网址：<https://naccl.top>
* 头像URL：[https://naccl.top/img/avatar.jpg](https://naccl.top/img/avatar.jpg)

仅凭个人喜好添加友链，请在收到我的回复邮件后再于贵站添加本站链接。原则上已添加的友链不会删除，如果你发现自己被移除了，恕不另行通知，只需和我一样做就好。

', 4
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 31);

INSERT INTO `site_setting` (`id`, `name_en`, `name_zh`, `value`, `type`)
SELECT 32, 'friendCommentEnabled', '友链页面评论开关', '1', 4
WHERE NOT EXISTS (SELECT 1 FROM `site_setting` WHERE `id` = 32);

INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `avatar`, `email`, `create_time`, `update_time`, `role`)
SELECT 1, 'Admin', '$2a$10$4wnwMW8Z4Bn6wR4K1YlbquQunlHM/4rvudVBX8oyfx16xeVtI6i7C', 'Admin', '/img/avatar.jpg', 'admin@naccl.top', '2020-09-21 16:47:18', '2020-09-21 16:47:22', 'ROLE_admin'
WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE `id` = 1);

COMMIT;
