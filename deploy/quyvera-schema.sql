--
-- PostgreSQL database dump
--

\restrict igy7yb6RSvpBupOWLSStRClW6FkXLkp5krTT3XlmGGBp0xoVeddfayGPqbvUf1M

-- Dumped from database version 18.7
-- Dumped by pg_dump version 19.0

-- Started on 2027-01-01 17:45:49

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 911 (class 1247 OID 16706)
-- Name: announcement_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.announcement_status AS ENUM (
    'draft',
    'published',
    'withdrawn'
);


--
-- TOC entry 890 (class 1247 OID 16582)
-- Name: comment_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.comment_status AS ENUM (
    'pending',
    'published',
    'rejected',
    'hidden'
);


--
-- TOC entry 902 (class 1247 OID 16671)
-- Name: favorite_target_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.favorite_target_type AS ENUM (
    'comment',
    'post'
);


--
-- TOC entry 896 (class 1247 OID 16650)
-- Name: like_target_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.like_target_type AS ENUM (
    'post',
    'comment'
);


--
-- TOC entry 920 (class 1247 OID 16762)
-- Name: notification_target_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.notification_target_type AS ENUM (
    'post',
    'comment',
    'user',
    'announcement'
);


--
-- TOC entry 917 (class 1247 OID 16743)
-- Name: notification_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.notification_type AS ENUM (
    'comment',
    'reply',
    'like_post',
    'follow',
    'system',
    'like_comment'
);


--
-- TOC entry 965 (class 1247 OID 17070)
-- Name: permission_source_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.permission_source_type AS ENUM (
    'system',
    'plugin',
    'custom'
);


--
-- TOC entry 962 (class 1247 OID 17064)
-- Name: permission_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.permission_status AS ENUM (
    'active',
    'disabled'
);


--
-- TOC entry 875 (class 1247 OID 16431)
-- Name: plate_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.plate_status AS ENUM (
    'active',
    'disabled',
    'hidden'
);


--
-- TOC entry 950 (class 1247 OID 16968)
-- Name: plugin_log_level; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.plugin_log_level AS ENUM (
    'trace',
    'debug',
    'info',
    'warn',
    'error'
);


--
-- TOC entry 944 (class 1247 OID 16920)
-- Name: plugin_log_source; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.plugin_log_source AS ENUM (
    'management',
    'runtime',
    'weaver',
    'plugin'
);


--
-- TOC entry 947 (class 1247 OID 16930)
-- Name: plugin_log_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.plugin_log_type AS ENUM (
    'install',
    'uninstall',
    'enable',
    'disable',
    'reload',
    'update',
    'discover',
    'load',
    'unload',
    'key_import',
    'trust_import',
    'key_revoke',
    'verify',
    'transform',
    'rollback',
    'synchronize',
    'config_update',
    'message'
);


--
-- TOC entry 938 (class 1247 OID 16870)
-- Name: plugin_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.plugin_status AS ENUM (
    'discovered',
    'loaded',
    'enabled',
    'disabled',
    'failed',
    'unloaded'
);


--
-- TOC entry 881 (class 1247 OID 16480)
-- Name: post_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.post_status AS ENUM (
    'pending',
    'published',
    'rejected',
    'hidden',
    'draft'
);


--
-- TOC entry 929 (class 1247 OID 16798)
-- Name: report_reason_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.report_reason_type AS ENUM (
    'span',
    'abuse',
    'pronography',
    'illegal',
    'infringement',
    'other'
);


--
-- TOC entry 932 (class 1247 OID 16812)
-- Name: report_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.report_status AS ENUM (
    'pending',
    'accepted',
    'rejected'
);


--
-- TOC entry 926 (class 1247 OID 16790)
-- Name: report_target_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.report_target_type AS ENUM (
    'post',
    'comment',
    'user'
);


--
-- TOC entry 956 (class 1247 OID 17033)
-- Name: role_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.role_status AS ENUM (
    'active',
    'disabled'
);


--
-- TOC entry 869 (class 1247 OID 16392)
-- Name: user_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.user_status AS ENUM (
    'normal',
    'disabled',
    'banned',
    'inactive'
);


--
-- TOC entry 236 (class 1255 OID 16423)
-- Name: update_update_time(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.update_update_time() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
    NEW.update_time = now();
    RETURN NEW;
END;
$$;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 227 (class 1259 OID 16713)
-- Name: qy_announcements; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_announcements (
    id bigint NOT NULL,
    title character varying(200) NOT NULL,
    content text NOT NULL,
    status public.announcement_status DEFAULT 'draft'::public.announcement_status NOT NULL,
    is_top boolean DEFAULT false NOT NULL,
    user_id bigint,
    published_time timestamp with time zone DEFAULT now(),
    create_time timestamp with time zone DEFAULT now() NOT NULL,
    update_time timestamp with time zone DEFAULT now() NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);


--
-- TOC entry 3737 (class 0 OID 0)
-- Dependencies: 227
-- Name: TABLE qy_announcements; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_announcements IS '公告表';


--
-- TOC entry 3738 (class 0 OID 0)
-- Dependencies: 227
-- Name: COLUMN qy_announcements.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_announcements.id IS '公告Id';


--
-- TOC entry 3739 (class 0 OID 0)
-- Dependencies: 227
-- Name: COLUMN qy_announcements.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_announcements.title IS '公告标题';


--
-- TOC entry 3740 (class 0 OID 0)
-- Dependencies: 227
-- Name: COLUMN qy_announcements.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_announcements.content IS '公告内容';


--
-- TOC entry 3741 (class 0 OID 0)
-- Dependencies: 227
-- Name: COLUMN qy_announcements.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_announcements.status IS '状态';


--
-- TOC entry 3742 (class 0 OID 0)
-- Dependencies: 227
-- Name: COLUMN qy_announcements.is_top; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_announcements.is_top IS '是否置顶';


--
-- TOC entry 3743 (class 0 OID 0)
-- Dependencies: 227
-- Name: COLUMN qy_announcements.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_announcements.user_id IS '发布者Id';


--
-- TOC entry 3744 (class 0 OID 0)
-- Dependencies: 227
-- Name: COLUMN qy_announcements.published_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_announcements.published_time IS '发布时间';


--
-- TOC entry 3745 (class 0 OID 0)
-- Dependencies: 227
-- Name: COLUMN qy_announcements.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_announcements.create_time IS '创建时间';


--
-- TOC entry 3746 (class 0 OID 0)
-- Dependencies: 227
-- Name: COLUMN qy_announcements.update_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_announcements.update_time IS '更新时间';


--
-- TOC entry 3747 (class 0 OID 0)
-- Dependencies: 227
-- Name: COLUMN qy_announcements.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_announcements.deleted IS '是否删除';


--
-- TOC entry 223 (class 1259 OID 16591)
-- Name: qy_comments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_comments (
    id bigint NOT NULL,
    post_id bigint CONSTRAINT qy_comments_content_id_not_null NOT NULL,
    user_id bigint,
    parent_id bigint DEFAULT 0 NOT NULL,
    reply_user_id bigint,
    content text,
    status public.comment_status DEFAULT 'pending'::public.comment_status NOT NULL,
    like_count bigint DEFAULT 0 NOT NULL,
    favorite_count bigint DEFAULT 0 NOT NULL,
    create_time timestamp with time zone DEFAULT now() NOT NULL,
    update_time timestamp with time zone DEFAULT now() NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    CONSTRAINT ck_qy_comments_content CHECK ((length(TRIM(BOTH FROM content)) > 0)),
    CONSTRAINT ck_qy_comments_favorite_count CHECK ((favorite_count >= 0)),
    CONSTRAINT ck_qy_comments_like_count CHECK ((like_count >= 0))
);


--
-- TOC entry 3748 (class 0 OID 0)
-- Dependencies: 223
-- Name: TABLE qy_comments; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_comments IS '评论表';


--
-- TOC entry 3749 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.id IS '评论Id';


--
-- TOC entry 3750 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.post_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.post_id IS '内容Id';


--
-- TOC entry 3751 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.user_id IS '评论者Id';


--
-- TOC entry 3752 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.parent_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.parent_id IS '父评论Id,0=顶级';


--
-- TOC entry 3753 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.reply_user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.reply_user_id IS '被回复用户Id';


--
-- TOC entry 3754 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.content IS '评论内容';


--
-- TOC entry 3755 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.status IS '评论状态';


--
-- TOC entry 3756 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.like_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.like_count IS '点赞数';


--
-- TOC entry 3757 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.favorite_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.favorite_count IS '收藏数量';


--
-- TOC entry 3758 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.create_time IS '创建时间';


--
-- TOC entry 3759 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.update_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.update_time IS '更新时间';


--
-- TOC entry 3760 (class 0 OID 0)
-- Dependencies: 223
-- Name: COLUMN qy_comments.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_comments.deleted IS '是否删除';


--
-- TOC entry 225 (class 1259 OID 16675)
-- Name: qy_favorites; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_favorites (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    target_type public.favorite_target_type NOT NULL,
    target_id bigint NOT NULL,
    create_time timestamp with time zone DEFAULT now() NOT NULL
);


--
-- TOC entry 3761 (class 0 OID 0)
-- Dependencies: 225
-- Name: TABLE qy_favorites; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_favorites IS '收藏表';


--
-- TOC entry 3762 (class 0 OID 0)
-- Dependencies: 225
-- Name: COLUMN qy_favorites.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_favorites.id IS '收藏Id';


--
-- TOC entry 3763 (class 0 OID 0)
-- Dependencies: 225
-- Name: COLUMN qy_favorites.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_favorites.user_id IS '收藏者Id';


--
-- TOC entry 3764 (class 0 OID 0)
-- Dependencies: 225
-- Name: COLUMN qy_favorites.target_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_favorites.target_type IS '目标类型';


--
-- TOC entry 3765 (class 0 OID 0)
-- Dependencies: 225
-- Name: COLUMN qy_favorites.target_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_favorites.target_id IS '目标Id';


--
-- TOC entry 3766 (class 0 OID 0)
-- Dependencies: 225
-- Name: COLUMN qy_favorites.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_favorites.create_time IS '创建时间';


--
-- TOC entry 226 (class 1259 OID 16690)
-- Name: qy_follows; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_follows (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    follow_user_id bigint NOT NULL,
    create_time timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT qy_follows_check CHECK ((user_id <> follow_user_id))
);


--
-- TOC entry 3767 (class 0 OID 0)
-- Dependencies: 226
-- Name: TABLE qy_follows; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_follows IS '关注表';


--
-- TOC entry 3768 (class 0 OID 0)
-- Dependencies: 226
-- Name: COLUMN qy_follows.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_follows.id IS '关注Id';


--
-- TOC entry 3769 (class 0 OID 0)
-- Dependencies: 226
-- Name: COLUMN qy_follows.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_follows.user_id IS '关注者';


--
-- TOC entry 3770 (class 0 OID 0)
-- Dependencies: 226
-- Name: COLUMN qy_follows.follow_user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_follows.follow_user_id IS '被关注者';


--
-- TOC entry 3771 (class 0 OID 0)
-- Dependencies: 226
-- Name: COLUMN qy_follows.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_follows.create_time IS '创建时间';


--
-- TOC entry 224 (class 1259 OID 16655)
-- Name: qy_likes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_likes (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    target_type public.like_target_type NOT NULL,
    target_id bigint NOT NULL,
    create_time timestamp with time zone DEFAULT now() NOT NULL
);


--
-- TOC entry 3772 (class 0 OID 0)
-- Dependencies: 224
-- Name: TABLE qy_likes; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_likes IS '点赞表';


--
-- TOC entry 3773 (class 0 OID 0)
-- Dependencies: 224
-- Name: COLUMN qy_likes.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_likes.id IS '点赞Id';


--
-- TOC entry 3774 (class 0 OID 0)
-- Dependencies: 224
-- Name: COLUMN qy_likes.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_likes.user_id IS '点赞者Id';


--
-- TOC entry 3775 (class 0 OID 0)
-- Dependencies: 224
-- Name: COLUMN qy_likes.target_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_likes.target_type IS '目标类型';


--
-- TOC entry 3776 (class 0 OID 0)
-- Dependencies: 224
-- Name: COLUMN qy_likes.target_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_likes.target_id IS '目标Id';


--
-- TOC entry 3777 (class 0 OID 0)
-- Dependencies: 224
-- Name: COLUMN qy_likes.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_likes.create_time IS '创建时间';


--
-- TOC entry 228 (class 1259 OID 16769)
-- Name: qy_notification; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_notification (
    id bigint NOT NULL,
    receiver_id bigint NOT NULL,
    sender_id bigint,
    type public.notification_type NOT NULL,
    target_type public.notification_target_type,
    target_id bigint,
    post_id bigint,
    title character varying(100) NOT NULL,
    content text NOT NULL,
    read_time timestamp with time zone,
    create_time timestamp with time zone DEFAULT now() NOT NULL
);


--
-- TOC entry 3778 (class 0 OID 0)
-- Dependencies: 228
-- Name: TABLE qy_notification; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_notification IS '通知表';


--
-- TOC entry 3779 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.id IS '通知Id';


--
-- TOC entry 3780 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.receiver_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.receiver_id IS '接收者Id';


--
-- TOC entry 3781 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.sender_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.sender_id IS '发布者Id';


--
-- TOC entry 3782 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.type IS '通知类型';


--
-- TOC entry 3783 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.target_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.target_type IS '关联目标类型';


--
-- TOC entry 3784 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.target_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.target_id IS '关联目标Id';


--
-- TOC entry 3785 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.post_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.post_id IS '关联帖子Id';


--
-- TOC entry 3786 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.title IS '通知标题';


--
-- TOC entry 3787 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.content IS '通知内容';


--
-- TOC entry 3788 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.read_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.read_time IS '阅读时间';


--
-- TOC entry 3789 (class 0 OID 0)
-- Dependencies: 228
-- Name: COLUMN qy_notification.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_notification.create_time IS '创建时间';


--
-- TOC entry 233 (class 1259 OID 17077)
-- Name: qy_permission; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_permission (
    id bigint NOT NULL,
    code character varying(255) NOT NULL,
    name character varying(128) NOT NULL,
    description character varying(512),
    module character varying(128) NOT NULL,
    source_type public.permission_source_type DEFAULT 'custom'::public.permission_source_type NOT NULL,
    source_id character varying(255),
    status public.permission_status DEFAULT 'active'::public.permission_status NOT NULL,
    sort_order integer DEFAULT 0 NOT NULL,
    create_time timestamp with time zone DEFAULT now() NOT NULL,
    update_time timestamp with time zone DEFAULT now() NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    CONSTRAINT qy_permission_check CHECK (((code)::text ~ '^[a-z0-9][a-z0-9_.-]*(:[a-z0-9][a-z0-9_.-]*)+$'::text))
);


--
-- TOC entry 3790 (class 0 OID 0)
-- Dependencies: 233
-- Name: TABLE qy_permission; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_permission IS '权限表';


--
-- TOC entry 3791 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.id IS '权限Id';


--
-- TOC entry 3792 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.code IS '权限编码';


--
-- TOC entry 3793 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.name IS '权限名称';


--
-- TOC entry 3794 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.description IS '权限描述';


--
-- TOC entry 3795 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.module; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.module IS '所属业务模块';


--
-- TOC entry 3796 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.source_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.source_type IS '来源类型';


--
-- TOC entry 3797 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.source_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.source_id IS '来源Id';


--
-- TOC entry 3798 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.status IS '权限状态';


--
-- TOC entry 3799 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.sort_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.sort_order IS '排序编号';


--
-- TOC entry 3800 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.create_time IS '创建时间';


--
-- TOC entry 3801 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.update_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.update_time IS '更新时间';


--
-- TOC entry 3802 (class 0 OID 0)
-- Dependencies: 233
-- Name: COLUMN qy_permission.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_permission.deleted IS '是否删除';


--
-- TOC entry 220 (class 1259 OID 16447)
-- Name: qy_plates; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_plates (
    id bigint NOT NULL,
    parent_id bigint DEFAULT 0 NOT NULL,
    name character varying(50) NOT NULL,
    description text,
    icon character varying(500),
    sort_order integer DEFAULT 0 CONSTRAINT qy_plates_order_not_null NOT NULL,
    status public.plate_status DEFAULT 'active'::public.plate_status NOT NULL,
    post_count bigint DEFAULT 0 NOT NULL,
    today_post_count bigint DEFAULT 0 NOT NULL,
    last_post_time timestamp with time zone,
    last_post_title character varying(100),
    view_count bigint DEFAULT 0 NOT NULL,
    moderator_count integer DEFAULT 0 NOT NULL,
    create_time timestamp with time zone DEFAULT now() NOT NULL,
    update_time timestamp with time zone DEFAULT now() NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    slug character varying(30) NOT NULL
);


--
-- TOC entry 3803 (class 0 OID 0)
-- Dependencies: 220
-- Name: TABLE qy_plates; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_plates IS '板块表';


--
-- TOC entry 3804 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.id IS '板块Id';


--
-- TOC entry 3805 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.parent_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.parent_id IS '父板块Id,0=顶级';


--
-- TOC entry 3806 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.name IS '板块名称';


--
-- TOC entry 3807 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.description IS '板块描述';


--
-- TOC entry 3808 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.icon; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.icon IS '图标';


--
-- TOC entry 3809 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.sort_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.sort_order IS '排序编号';


--
-- TOC entry 3810 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.status IS '板块状态';


--
-- TOC entry 3811 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.post_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.post_count IS '帖子数量';


--
-- TOC entry 3812 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.today_post_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.today_post_count IS '今日发帖数';


--
-- TOC entry 3813 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.last_post_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.last_post_time IS '最后发帖时间';


--
-- TOC entry 3814 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.last_post_title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.last_post_title IS '最新帖子标题';


--
-- TOC entry 3815 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.view_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.view_count IS '累计浏览量';


--
-- TOC entry 3816 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.moderator_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.moderator_count IS '板块版主数';


--
-- TOC entry 3817 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.create_time IS '创建时间';


--
-- TOC entry 3818 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.update_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.update_time IS '更新时间';


--
-- TOC entry 3819 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.deleted IS '是否删除';


--
-- TOC entry 3820 (class 0 OID 0)
-- Dependencies: 220
-- Name: COLUMN qy_plates.slug; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plates.slug IS 'URL别名';


--
-- TOC entry 231 (class 1259 OID 16979)
-- Name: qy_plugin_logs; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_plugin_logs (
    id bigint NOT NULL,
    plugin_id character varying(128),
    plugin_version character varying(64),
    source public.plugin_log_source NOT NULL,
    type public.plugin_log_type NOT NULL,
    level public.plugin_log_level DEFAULT 'info'::public.plugin_log_level NOT NULL,
    message text NOT NULL,
    stack_trace text,
    operator_id bigint,
    success boolean,
    duration bigint,
    trace_id character varying(64),
    metadata jsonb DEFAULT '{}'::jsonb NOT NULL,
    create_time timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT ck_plugin_logs_duration CHECK (((duration IS NULL) OR (duration >= 0))),
    CONSTRAINT ck_plugin_logs_metadata CHECK ((jsonb_typeof(metadata) = 'object'::text))
);


--
-- TOC entry 3821 (class 0 OID 0)
-- Dependencies: 231
-- Name: TABLE qy_plugin_logs; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_plugin_logs IS '插件操作及运行日志表';


--
-- TOC entry 3822 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.id IS '日志主键ID';


--
-- TOC entry 3823 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.plugin_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.plugin_id IS '插件业务ID';


--
-- TOC entry 3824 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.plugin_version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.plugin_version IS '插件版本号';


--
-- TOC entry 3825 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.source IS '日志来源';


--
-- TOC entry 3826 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.type IS '日志事件类型';


--
-- TOC entry 3827 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.level; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.level IS '日志等级';


--
-- TOC entry 3828 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.message; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.message IS '日志内容';


--
-- TOC entry 3829 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.stack_trace; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.stack_trace IS '异常堆栈';


--
-- TOC entry 3830 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.operator_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.operator_id IS '操作者用户ID';


--
-- TOC entry 3831 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.success; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.success IS '操作是否成功';


--
-- TOC entry 3832 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.duration; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.duration IS '执行耗时，单位毫秒';


--
-- TOC entry 3833 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.trace_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.trace_id IS '操作链路追踪ID';


--
-- TOC entry 3834 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.metadata; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.metadata IS '额外日志元数据';


--
-- TOC entry 3835 (class 0 OID 0)
-- Dependencies: 231
-- Name: COLUMN qy_plugin_logs.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugin_logs.create_time IS '日志创建时间';


--
-- TOC entry 230 (class 1259 OID 16883)
-- Name: qy_plugins; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_plugins (
    id bigint NOT NULL,
    plugin_id character varying(128) NOT NULL,
    name character varying(128) NOT NULL,
    version character varying(64) NOT NULL,
    api_version character varying(64) NOT NULL,
    description text,
    main_class character varying(512) NOT NULL,
    status public.plugin_status DEFAULT 'discovered'::public.plugin_status NOT NULL,
    installed boolean DEFAULT false NOT NULL,
    error_message text,
    installer_id bigint,
    create_time timestamp with time zone DEFAULT now() NOT NULL,
    update_time timestamp with time zone DEFAULT now() NOT NULL,
    authors text[] DEFAULT '{}'::text[]
);


--
-- TOC entry 3836 (class 0 OID 0)
-- Dependencies: 230
-- Name: TABLE qy_plugins; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_plugins IS '插件表';


--
-- TOC entry 3837 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.id IS '插件Id';


--
-- TOC entry 3838 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.plugin_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.plugin_id IS '插件业务Id';


--
-- TOC entry 3839 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.name IS '插件名称';


--
-- TOC entry 3840 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.version IS '插件版本号';


--
-- TOC entry 3841 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.api_version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.api_version IS '插件Api版本号';


--
-- TOC entry 3842 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.description IS '插件描述';


--
-- TOC entry 3843 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.main_class; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.main_class IS '插件主类';


--
-- TOC entry 3844 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.status IS '插件状态';


--
-- TOC entry 3845 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.installed; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.installed IS '是否安装';


--
-- TOC entry 3846 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.error_message; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.error_message IS '最新运行错误';


--
-- TOC entry 3847 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.installer_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.installer_id IS '安装者Id';


--
-- TOC entry 3848 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.create_time IS '创建时间';


--
-- TOC entry 3849 (class 0 OID 0)
-- Dependencies: 230
-- Name: COLUMN qy_plugins.update_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_plugins.update_time IS '更新时间';


--
-- TOC entry 222 (class 1259 OID 16546)
-- Name: qy_post_types; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_post_types (
    id bigint CONSTRAINT qy_post_type_id_not_null NOT NULL,
    code character varying(50) CONSTRAINT qy_post_type_code_not_null NOT NULL,
    name character varying(50) CONSTRAINT qy_post_type_name_not_null NOT NULL,
    description character varying(255) CONSTRAINT qy_post_type_description_not_null NOT NULL,
    template_key character varying(100) CONSTRAINT qy_post_type_template_key_not_null NOT NULL,
    config jsonb DEFAULT '{}'::jsonb CONSTRAINT qy_post_type_config_not_null NOT NULL,
    sort_order integer DEFAULT 0 CONSTRAINT qy_post_type_sort_order_not_null NOT NULL,
    enabled boolean DEFAULT true CONSTRAINT qy_post_type_enabled_not_null NOT NULL,
    create_time timestamp with time zone DEFAULT now() CONSTRAINT qy_post_type_create_time_not_null NOT NULL,
    update_time timestamp with time zone DEFAULT now() CONSTRAINT qy_post_type_update_time_not_null NOT NULL,
    deleted boolean DEFAULT false CONSTRAINT qy_post_type_deleted_not_null NOT NULL
);


--
-- TOC entry 3850 (class 0 OID 0)
-- Dependencies: 222
-- Name: TABLE qy_post_types; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_post_types IS '帖子类型表';


--
-- TOC entry 3851 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.id IS '类型Id';


--
-- TOC entry 3852 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.code IS '类型编码';


--
-- TOC entry 3853 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.name IS '类型名称';


--
-- TOC entry 3854 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.description IS '类型描述';


--
-- TOC entry 3855 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.template_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.template_key IS '详情页模板标识';


--
-- TOC entry 3856 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.config IS '类型扩展配置';


--
-- TOC entry 3857 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.sort_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.sort_order IS '排序编号';


--
-- TOC entry 3858 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.enabled IS '是否启用';


--
-- TOC entry 3859 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.create_time IS '创建时间';


--
-- TOC entry 3860 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.update_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.update_time IS '更新时间';


--
-- TOC entry 3861 (class 0 OID 0)
-- Dependencies: 222
-- Name: COLUMN qy_post_types.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_post_types.deleted IS '是否删除';


--
-- TOC entry 221 (class 1259 OID 16497)
-- Name: qy_posts; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_posts (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    plate_id bigint NOT NULL,
    title character varying(255) NOT NULL,
    content text NOT NULL,
    summary character varying(500),
    post_type_id bigint NOT NULL,
    status public.post_status DEFAULT 'draft'::public.post_status NOT NULL,
    is_top boolean DEFAULT false NOT NULL,
    is_essence boolean DEFAULT false NOT NULL,
    is_locked boolean DEFAULT false,
    view_count bigint DEFAULT 0 NOT NULL,
    like_count bigint DEFAULT 0 NOT NULL,
    comment_count bigint DEFAULT 0 NOT NULL,
    favorite_count bigint DEFAULT 0 NOT NULL,
    create_time timestamp with time zone DEFAULT now() NOT NULL,
    update_time timestamp with time zone DEFAULT now() NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);


--
-- TOC entry 3862 (class 0 OID 0)
-- Dependencies: 221
-- Name: TABLE qy_posts; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_posts IS '帖子表';


--
-- TOC entry 3863 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.id IS '帖子Id';


--
-- TOC entry 3864 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.user_id IS '作者Id';


--
-- TOC entry 3865 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.plate_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.plate_id IS '板块Id';


--
-- TOC entry 3866 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.title IS '帖子标题';


--
-- TOC entry 3867 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.content IS '帖子正文';


--
-- TOC entry 3868 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.summary; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.summary IS '帖子摘要';


--
-- TOC entry 3869 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.post_type_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.post_type_id IS '类型Id';


--
-- TOC entry 3870 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.status IS '状态';


--
-- TOC entry 3871 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.is_top; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.is_top IS '是否置顶';


--
-- TOC entry 3872 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.is_essence; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.is_essence IS '是否精华';


--
-- TOC entry 3873 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.is_locked; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.is_locked IS '是否锁定';


--
-- TOC entry 3874 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.view_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.view_count IS '浏览数量';


--
-- TOC entry 3875 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.like_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.like_count IS '点赞数量';


--
-- TOC entry 3876 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.comment_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.comment_count IS '评论数量';


--
-- TOC entry 3877 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.favorite_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.favorite_count IS '收藏数量';


--
-- TOC entry 3878 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.create_time IS '创建时间';


--
-- TOC entry 3879 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.update_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.update_time IS '更新时间';


--
-- TOC entry 3880 (class 0 OID 0)
-- Dependencies: 221
-- Name: COLUMN qy_posts.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_posts.deleted IS '是否删除';


--
-- TOC entry 229 (class 1259 OID 16843)
-- Name: qy_report; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_report (
    id bigint NOT NULL,
    reporter_id bigint NOT NULL,
    target_type public.report_target_type NOT NULL,
    target_id bigint NOT NULL,
    reason_type public.report_reason_type NOT NULL,
    description character varying(500),
    status public.report_status NOT NULL,
    handler_id bigint,
    handle_remark character varying(500),
    handled_time timestamp with time zone,
    create_time timestamp with time zone DEFAULT now() NOT NULL,
    update_time timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT qy_report_check CHECK ((reporter_id > 0)),
    CONSTRAINT qy_report_check_1 CHECK ((target_id > 0)),
    CONSTRAINT qy_report_check_2 CHECK (((handler_id IS NULL) OR (handler_id > 0))),
    CONSTRAINT qy_report_check_3 CHECK (((target_type <> 'user'::public.report_target_type) OR (target_id <> reporter_id)))
);


--
-- TOC entry 3881 (class 0 OID 0)
-- Dependencies: 229
-- Name: TABLE qy_report; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_report IS '举报表';


--
-- TOC entry 3882 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.id IS '举报Id';


--
-- TOC entry 3883 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.reporter_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.reporter_id IS '举报者Id';


--
-- TOC entry 3884 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.target_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.target_type IS '目标类型';


--
-- TOC entry 3885 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.target_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.target_id IS '目标Id';


--
-- TOC entry 3886 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.reason_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.reason_type IS '原因类型';


--
-- TOC entry 3887 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.description IS '补充说明';


--
-- TOC entry 3888 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.status IS '处理状态';


--
-- TOC entry 3889 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.handler_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.handler_id IS '审核管理员Id';


--
-- TOC entry 3890 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.handle_remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.handle_remark IS '审核备注';


--
-- TOC entry 3891 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.handled_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.handled_time IS '审核时间';


--
-- TOC entry 3892 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.create_time IS '创建时间';


--
-- TOC entry 3893 (class 0 OID 0)
-- Dependencies: 229
-- Name: COLUMN qy_report.update_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_report.update_time IS '更新时间';


--
-- TOC entry 232 (class 1259 OID 17037)
-- Name: qy_role; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_role (
    id bigint NOT NULL,
    code character varying(64) NOT NULL,
    name character varying(64) NOT NULL,
    description character varying(512),
    status public.role_status DEFAULT 'active'::public.role_status NOT NULL,
    builtin boolean DEFAULT false NOT NULL,
    sort_order integer DEFAULT 0 NOT NULL,
    create_time timestamp with time zone DEFAULT now() NOT NULL,
    update_time timestamp with time zone DEFAULT now() NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    CONSTRAINT qy_role_check CHECK (((code)::text ~ '^[A-Z][A-Z0-9_]*$'::text))
);


--
-- TOC entry 3894 (class 0 OID 0)
-- Dependencies: 232
-- Name: TABLE qy_role; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_role IS '角色表';


--
-- TOC entry 3895 (class 0 OID 0)
-- Dependencies: 232
-- Name: COLUMN qy_role.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role.id IS '角色Id';


--
-- TOC entry 3896 (class 0 OID 0)
-- Dependencies: 232
-- Name: COLUMN qy_role.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role.code IS '角色编码';


--
-- TOC entry 3897 (class 0 OID 0)
-- Dependencies: 232
-- Name: COLUMN qy_role.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role.name IS '角色名称';


--
-- TOC entry 3898 (class 0 OID 0)
-- Dependencies: 232
-- Name: COLUMN qy_role.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role.description IS '角色描述';


--
-- TOC entry 3899 (class 0 OID 0)
-- Dependencies: 232
-- Name: COLUMN qy_role.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role.status IS '角色状态';


--
-- TOC entry 3900 (class 0 OID 0)
-- Dependencies: 232
-- Name: COLUMN qy_role.builtin; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role.builtin IS '是否内置';


--
-- TOC entry 3901 (class 0 OID 0)
-- Dependencies: 232
-- Name: COLUMN qy_role.sort_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role.sort_order IS '排序编号';


--
-- TOC entry 3902 (class 0 OID 0)
-- Dependencies: 232
-- Name: COLUMN qy_role.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role.create_time IS '创建时间';


--
-- TOC entry 3903 (class 0 OID 0)
-- Dependencies: 232
-- Name: COLUMN qy_role.update_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role.update_time IS '更新时间';


--
-- TOC entry 3904 (class 0 OID 0)
-- Dependencies: 232
-- Name: COLUMN qy_role.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role.deleted IS '是否删除';


--
-- TOC entry 235 (class 1259 OID 17116)
-- Name: qy_role_permissions; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_role_permissions (
    id bigint NOT NULL,
    role_id bigint NOT NULL,
    permission_id bigint NOT NULL,
    create_by bigint,
    create_time timestamp with time zone DEFAULT now() NOT NULL
);


--
-- TOC entry 3905 (class 0 OID 0)
-- Dependencies: 235
-- Name: TABLE qy_role_permissions; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_role_permissions IS '角色权限关联表';


--
-- TOC entry 3906 (class 0 OID 0)
-- Dependencies: 235
-- Name: COLUMN qy_role_permissions.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role_permissions.id IS '记录Id';


--
-- TOC entry 3907 (class 0 OID 0)
-- Dependencies: 235
-- Name: COLUMN qy_role_permissions.role_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role_permissions.role_id IS '角色Id';


--
-- TOC entry 3908 (class 0 OID 0)
-- Dependencies: 235
-- Name: COLUMN qy_role_permissions.permission_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role_permissions.permission_id IS '权限Id';


--
-- TOC entry 3909 (class 0 OID 0)
-- Dependencies: 235
-- Name: COLUMN qy_role_permissions.create_by; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role_permissions.create_by IS '分配者Id';


--
-- TOC entry 3910 (class 0 OID 0)
-- Dependencies: 235
-- Name: COLUMN qy_role_permissions.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_role_permissions.create_time IS '创建时间';


--
-- TOC entry 234 (class 1259 OID 17103)
-- Name: qy_user_roles; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_user_roles (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    role_id bigint NOT NULL,
    create_by bigint,
    create_time timestamp with time zone DEFAULT now() NOT NULL
);


--
-- TOC entry 3911 (class 0 OID 0)
-- Dependencies: 234
-- Name: TABLE qy_user_roles; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_user_roles IS '用户角色关联表';


--
-- TOC entry 3912 (class 0 OID 0)
-- Dependencies: 234
-- Name: COLUMN qy_user_roles.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_user_roles.id IS '记录Id';


--
-- TOC entry 3913 (class 0 OID 0)
-- Dependencies: 234
-- Name: COLUMN qy_user_roles.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_user_roles.user_id IS '用户Id';


--
-- TOC entry 3914 (class 0 OID 0)
-- Dependencies: 234
-- Name: COLUMN qy_user_roles.role_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_user_roles.role_id IS '角色Id';


--
-- TOC entry 3915 (class 0 OID 0)
-- Dependencies: 234
-- Name: COLUMN qy_user_roles.create_by; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_user_roles.create_by IS '分配者Id';


--
-- TOC entry 3916 (class 0 OID 0)
-- Dependencies: 234
-- Name: COLUMN qy_user_roles.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_user_roles.create_time IS '创建时间';


--
-- TOC entry 219 (class 1259 OID 16401)
-- Name: qy_users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.qy_users (
    id bigint CONSTRAINT qy_user_id_not_null NOT NULL,
    username character varying(50) CONSTRAINT qy_user_username_not_null NOT NULL,
    password character varying(100) CONSTRAINT qy_user_password_not_null NOT NULL,
    phone character varying(20),
    email character varying(100),
    status public.user_status DEFAULT 'inactive'::public.user_status,
    register_ip character varying(50),
    last_login_time timestamp with time zone,
    last_login_ip character varying(50),
    create_time timestamp with time zone DEFAULT now() CONSTRAINT qy_user_create_time_not_null NOT NULL,
    update_time timestamp with time zone DEFAULT now() CONSTRAINT qy_user_update_time_not_null NOT NULL,
    deleted boolean DEFAULT false CONSTRAINT qy_user_deleted_not_null NOT NULL,
    auth_version bigint DEFAULT 0 NOT NULL,
    email_verified boolean DEFAULT false NOT NULL
);


--
-- TOC entry 3917 (class 0 OID 0)
-- Dependencies: 219
-- Name: TABLE qy_users; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.qy_users IS '用户表';


--
-- TOC entry 3918 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.id IS '用户Id';


--
-- TOC entry 3919 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.username; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.username IS '用户名';


--
-- TOC entry 3920 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.password IS '密码';


--
-- TOC entry 3921 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.phone; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.phone IS '手机号';


--
-- TOC entry 3922 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.email; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.email IS '邮箱地址';


--
-- TOC entry 3923 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.status IS '状态';


--
-- TOC entry 3924 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.register_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.register_ip IS '注册IP';


--
-- TOC entry 3925 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.last_login_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.last_login_time IS '最后登录时间';


--
-- TOC entry 3926 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.last_login_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.last_login_ip IS '最后登录Ip';


--
-- TOC entry 3927 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.create_time IS '创建时间';


--
-- TOC entry 3928 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.update_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.update_time IS '更新时间';


--
-- TOC entry 3929 (class 0 OID 0)
-- Dependencies: 219
-- Name: COLUMN qy_users.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.qy_users.deleted IS '是否删除';


--
-- TOC entry 3526 (class 2606 OID 16733)
-- Name: qy_announcements qy_announcements_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_announcements
    ADD CONSTRAINT qy_announcements_pk PRIMARY KEY (id);


--
-- TOC entry 3504 (class 2606 OID 16613)
-- Name: qy_comments qy_comments_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_comments
    ADD CONSTRAINT qy_comments_pk PRIMARY KEY (id);


--
-- TOC entry 3514 (class 2606 OID 16685)
-- Name: qy_favorites qy_favorites_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_favorites
    ADD CONSTRAINT qy_favorites_pk PRIMARY KEY (id);


--
-- TOC entry 3517 (class 2606 OID 16687)
-- Name: qy_favorites qy_favorites_unique; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_favorites
    ADD CONSTRAINT qy_favorites_unique UNIQUE (user_id, target_type, target_id);


--
-- TOC entry 3521 (class 2606 OID 16700)
-- Name: qy_follows qy_follows_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_follows
    ADD CONSTRAINT qy_follows_pk PRIMARY KEY (id);


--
-- TOC entry 3523 (class 2606 OID 16702)
-- Name: qy_follows qy_follows_unique; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_follows
    ADD CONSTRAINT qy_follows_unique UNIQUE (user_id, follow_user_id);


--
-- TOC entry 3510 (class 2606 OID 16665)
-- Name: qy_likes qy_likes_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_likes
    ADD CONSTRAINT qy_likes_pk PRIMARY KEY (id);


--
-- TOC entry 3531 (class 2606 OID 16782)
-- Name: qy_notification qy_notification_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_notification
    ADD CONSTRAINT qy_notification_pk PRIMARY KEY (id);


--
-- TOC entry 3562 (class 2606 OID 17099)
-- Name: qy_permission qy_permission_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_permission
    ADD CONSTRAINT qy_permission_pk PRIMARY KEY (id);


--
-- TOC entry 3487 (class 2606 OID 16475)
-- Name: qy_plates qy_plates_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_plates
    ADD CONSTRAINT qy_plates_pk PRIMARY KEY (id);


--
-- TOC entry 3554 (class 2606 OID 16997)
-- Name: qy_plugin_logs qy_plugin_logs_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_plugin_logs
    ADD CONSTRAINT qy_plugin_logs_pkey PRIMARY KEY (id);


--
-- TOC entry 3544 (class 2606 OID 16905)
-- Name: qy_plugins qy_plugins_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_plugins
    ADD CONSTRAINT qy_plugins_pk PRIMARY KEY (id);


--
-- TOC entry 3498 (class 2606 OID 16569)
-- Name: qy_post_types qy_post_type_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_post_types
    ADD CONSTRAINT qy_post_type_pk PRIMARY KEY (id);


--
-- TOC entry 3500 (class 2606 OID 16571)
-- Name: qy_post_types qy_post_type_unique; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_post_types
    ADD CONSTRAINT qy_post_type_unique UNIQUE (code);


--
-- TOC entry 3492 (class 2606 OID 16530)
-- Name: qy_posts qy_posts_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_posts
    ADD CONSTRAINT qy_posts_pk PRIMARY KEY (id);


--
-- TOC entry 3537 (class 2606 OID 16863)
-- Name: qy_report qy_report_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_report
    ADD CONSTRAINT qy_report_pk PRIMARY KEY (id);


--
-- TOC entry 3571 (class 2606 OID 17125)
-- Name: qy_role_permissions qy_role_permissions_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_role_permissions
    ADD CONSTRAINT qy_role_permissions_pk PRIMARY KEY (id);


--
-- TOC entry 3573 (class 2606 OID 17127)
-- Name: qy_role_permissions qy_role_permissions_unique; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_role_permissions
    ADD CONSTRAINT qy_role_permissions_unique UNIQUE (role_id, permission_id);


--
-- TOC entry 3556 (class 2606 OID 17058)
-- Name: qy_role qy_role_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_role
    ADD CONSTRAINT qy_role_pk PRIMARY KEY (id);


--
-- TOC entry 3559 (class 2606 OID 17060)
-- Name: qy_role qy_role_unique; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_role
    ADD CONSTRAINT qy_role_unique UNIQUE (code);


--
-- TOC entry 3479 (class 2606 OID 16416)
-- Name: qy_users qy_user_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_users
    ADD CONSTRAINT qy_user_pk PRIMARY KEY (id);


--
-- TOC entry 3565 (class 2606 OID 17112)
-- Name: qy_user_roles qy_user_roles_pk; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_user_roles
    ADD CONSTRAINT qy_user_roles_pk PRIMARY KEY (id);


--
-- TOC entry 3567 (class 2606 OID 17114)
-- Name: qy_user_roles qy_user_roles_unique; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_user_roles
    ADD CONSTRAINT qy_user_roles_unique UNIQUE (user_id, role_id);


--
-- TOC entry 3481 (class 2606 OID 16422)
-- Name: qy_users qy_user_uk_email; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_users
    ADD CONSTRAINT qy_user_uk_email UNIQUE (email);


--
-- TOC entry 3483 (class 2606 OID 16420)
-- Name: qy_users qy_user_uk_phone; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_users
    ADD CONSTRAINT qy_user_uk_phone UNIQUE (phone);


--
-- TOC entry 3485 (class 2606 OID 16418)
-- Name: qy_users qy_user_uk_username; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_users
    ADD CONSTRAINT qy_user_uk_username UNIQUE (username);


--
-- TOC entry 3512 (class 2606 OID 16667)
-- Name: qy_likes uq_qy_likes_user_target; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_likes
    ADD CONSTRAINT uq_qy_likes_user_target UNIQUE (user_id, target_type, target_id);


--
-- TOC entry 3546 (class 1259 OID 17004)
-- Name: idx_plugin_logs_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_plugin_logs_create_time ON public.qy_plugin_logs USING btree (create_time DESC, id DESC);


--
-- TOC entry 3547 (class 1259 OID 17001)
-- Name: idx_plugin_logs_level_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_plugin_logs_level_time ON public.qy_plugin_logs USING btree (level, create_time DESC);


--
-- TOC entry 3548 (class 1259 OID 17002)
-- Name: idx_plugin_logs_operator_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_plugin_logs_operator_time ON public.qy_plugin_logs USING btree (operator_id, create_time DESC) WHERE (operator_id IS NOT NULL);


--
-- TOC entry 3549 (class 1259 OID 16998)
-- Name: idx_plugin_logs_plugin_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_plugin_logs_plugin_time ON public.qy_plugin_logs USING btree (plugin_id, create_time DESC, id DESC);


--
-- TOC entry 3550 (class 1259 OID 16999)
-- Name: idx_plugin_logs_source_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_plugin_logs_source_time ON public.qy_plugin_logs USING btree (source, create_time DESC);


--
-- TOC entry 3551 (class 1259 OID 17003)
-- Name: idx_plugin_logs_trace_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_plugin_logs_trace_id ON public.qy_plugin_logs USING btree (trace_id) WHERE (trace_id IS NOT NULL);


--
-- TOC entry 3552 (class 1259 OID 17000)
-- Name: idx_plugin_logs_type_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_plugin_logs_type_time ON public.qy_plugin_logs USING btree (type, create_time DESC);


--
-- TOC entry 3507 (class 1259 OID 16668)
-- Name: idx_qy_likes_target; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_qy_likes_target ON public.qy_likes USING btree (target_type, target_id);


--
-- TOC entry 3508 (class 1259 OID 16669)
-- Name: idx_qy_likes_user_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_qy_likes_user_time ON public.qy_likes USING btree (user_id, create_time DESC);


--
-- TOC entry 3535 (class 1259 OID 16867)
-- Name: idx_report_handler_handled; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_report_handler_handled ON public.qy_report USING btree (handler_id, handled_time DESC, id DESC) WHERE (handler_id IS NOT NULL);


--
-- TOC entry 3527 (class 1259 OID 16737)
-- Name: qy_announcements_status_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_announcements_status_idx ON public.qy_announcements USING btree (status, published_time);


--
-- TOC entry 3528 (class 1259 OID 16738)
-- Name: qy_announcements_status_is_top_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_announcements_status_is_top_idx ON public.qy_announcements USING btree (status, is_top, published_time);


--
-- TOC entry 3529 (class 1259 OID 16739)
-- Name: qy_announcements_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_announcements_user_id_idx ON public.qy_announcements USING btree (user_id);


--
-- TOC entry 3501 (class 1259 OID 16633)
-- Name: qy_comments_create_time_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_comments_create_time_idx ON public.qy_comments USING btree (create_time);


--
-- TOC entry 3502 (class 1259 OID 16631)
-- Name: qy_comments_parent_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_comments_parent_id_idx ON public.qy_comments USING btree (parent_id, create_time);


--
-- TOC entry 3505 (class 1259 OID 16630)
-- Name: qy_comments_post_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_comments_post_id_idx ON public.qy_comments USING btree (post_id, create_time);


--
-- TOC entry 3506 (class 1259 OID 16632)
-- Name: qy_comments_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_comments_user_id_idx ON public.qy_comments USING btree (user_id, create_time);


--
-- TOC entry 3515 (class 1259 OID 16688)
-- Name: qy_favorites_target_type_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_favorites_target_type_idx ON public.qy_favorites USING btree (target_type, target_id);


--
-- TOC entry 3518 (class 1259 OID 16689)
-- Name: qy_favorites_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_favorites_user_id_idx ON public.qy_favorites USING btree (user_id, create_time);


--
-- TOC entry 3519 (class 1259 OID 16704)
-- Name: qy_follows_follow_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_follows_follow_user_id_idx ON public.qy_follows USING btree (follow_user_id);


--
-- TOC entry 3524 (class 1259 OID 16703)
-- Name: qy_follows_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_follows_user_id_idx ON public.qy_follows USING btree (user_id);


--
-- TOC entry 3532 (class 1259 OID 16783)
-- Name: qy_notification_receiver_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_notification_receiver_id_idx ON public.qy_notification USING btree (receiver_id, create_time, id);


--
-- TOC entry 3533 (class 1259 OID 16784)
-- Name: qy_notification_receiver_id_read_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_notification_receiver_id_read_idx ON public.qy_notification USING btree (receiver_id, read_time);


--
-- TOC entry 3534 (class 1259 OID 16785)
-- Name: qy_notification_receiver_id_type_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_notification_receiver_id_type_idx ON public.qy_notification USING btree (receiver_id, type, create_time, id);


--
-- TOC entry 3560 (class 1259 OID 17101)
-- Name: qy_permission_module_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_permission_module_idx ON public.qy_permission USING btree (module, sort_order, id);


--
-- TOC entry 3563 (class 1259 OID 17102)
-- Name: qy_permission_source_type_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_permission_source_type_idx ON public.qy_permission USING btree (source_type, source_id);


--
-- TOC entry 3542 (class 1259 OID 16907)
-- Name: qy_plugins_installed_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_plugins_installed_idx ON public.qy_plugins USING btree (installed);


--
-- TOC entry 3545 (class 1259 OID 16906)
-- Name: qy_plugins_status_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_plugins_status_idx ON public.qy_plugins USING btree (status);


--
-- TOC entry 3494 (class 1259 OID 16573)
-- Name: qy_post_type_code_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_post_type_code_idx ON public.qy_post_types USING btree (code);


--
-- TOC entry 3495 (class 1259 OID 16574)
-- Name: qy_post_type_enabled_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_post_type_enabled_idx ON public.qy_post_types USING btree (enabled);


--
-- TOC entry 3496 (class 1259 OID 16572)
-- Name: qy_post_type_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_post_type_id_idx ON public.qy_post_types USING btree (id);


--
-- TOC entry 3488 (class 1259 OID 16543)
-- Name: qy_posts_create_time_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_posts_create_time_idx ON public.qy_posts USING btree (create_time, status);


--
-- TOC entry 3489 (class 1259 OID 16541)
-- Name: qy_posts_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_posts_id_idx ON public.qy_posts USING btree (id);


--
-- TOC entry 3490 (class 1259 OID 16544)
-- Name: qy_posts_is_top_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_posts_is_top_idx ON public.qy_posts USING btree (is_top, create_time);


--
-- TOC entry 3493 (class 1259 OID 16542)
-- Name: qy_posts_plate_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_posts_plate_id_idx ON public.qy_posts USING btree (plate_id, create_time);


--
-- TOC entry 3538 (class 1259 OID 16866)
-- Name: qy_report_reason_type_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_report_reason_type_idx ON public.qy_report USING btree (reason_type, target_id, create_time DESC);


--
-- TOC entry 3539 (class 1259 OID 16864)
-- Name: qy_report_reporter_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_report_reporter_id_idx ON public.qy_report USING btree (reporter_id, create_time DESC, id DESC);


--
-- TOC entry 3540 (class 1259 OID 16865)
-- Name: qy_report_status_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_report_status_idx ON public.qy_report USING btree (status, create_time DESC, id DESC);


--
-- TOC entry 3569 (class 1259 OID 17128)
-- Name: qy_role_permissions_permission_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_role_permissions_permission_id_idx ON public.qy_role_permissions USING btree (permission_id, role_id);


--
-- TOC entry 3557 (class 1259 OID 17062)
-- Name: qy_role_status_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_role_status_idx ON public.qy_role USING btree (status, sort_order, id);


--
-- TOC entry 3568 (class 1259 OID 17115)
-- Name: qy_user_roles_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX qy_user_roles_user_id_idx ON public.qy_user_roles USING btree (user_id, role_id);


--
-- TOC entry 3541 (class 1259 OID 16868)
-- Name: uk_report_pending_target; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_report_pending_target ON public.qy_report USING btree (reporter_id, target_type, target_id) WHERE (status = 'pending'::public.report_status);


--
-- TOC entry 3584 (class 2620 OID 16614)
-- Name: qy_comments trg_qy_comments_update_time; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_qy_comments_update_time BEFORE UPDATE ON public.qy_comments FOR EACH ROW EXECUTE FUNCTION public.update_update_time();


--
-- TOC entry 3581 (class 2620 OID 16476)
-- Name: qy_plates trg_qy_plates_update_time; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_qy_plates_update_time BEFORE UPDATE ON public.qy_plates FOR EACH ROW EXECUTE FUNCTION public.update_update_time();


--
-- TOC entry 3583 (class 2620 OID 16575)
-- Name: qy_post_types trg_qy_post_type_update_time; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_qy_post_type_update_time BEFORE UPDATE ON public.qy_post_types FOR EACH ROW EXECUTE FUNCTION public.update_update_time();


--
-- TOC entry 3582 (class 2620 OID 16545)
-- Name: qy_posts trg_qy_posts_update_time; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_qy_posts_update_time BEFORE UPDATE ON public.qy_posts FOR EACH ROW EXECUTE FUNCTION public.update_update_time();


--
-- TOC entry 3580 (class 2620 OID 16425)
-- Name: qy_users trg_qy_users_update_time; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trg_qy_users_update_time BEFORE UPDATE ON public.qy_users FOR EACH ROW EXECUTE FUNCTION public.update_update_time();


--
-- TOC entry 3577 (class 2606 OID 16615)
-- Name: qy_comments qy_comments_qy_posts_fk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_comments
    ADD CONSTRAINT qy_comments_qy_posts_fk FOREIGN KEY (post_id) REFERENCES public.qy_posts(id);


--
-- TOC entry 3578 (class 2606 OID 16620)
-- Name: qy_comments qy_comments_qy_users_fk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_comments
    ADD CONSTRAINT qy_comments_qy_users_fk FOREIGN KEY (user_id) REFERENCES public.qy_users(id);


--
-- TOC entry 3579 (class 2606 OID 16625)
-- Name: qy_comments qy_comments_qy_users_fk_1; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_comments
    ADD CONSTRAINT qy_comments_qy_users_fk_1 FOREIGN KEY (reply_user_id) REFERENCES public.qy_users(id);


--
-- TOC entry 3574 (class 2606 OID 16531)
-- Name: qy_posts qy_posts_qy_plates_fk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_posts
    ADD CONSTRAINT qy_posts_qy_plates_fk FOREIGN KEY (plate_id) REFERENCES public.qy_plates(id);


--
-- TOC entry 3575 (class 2606 OID 16576)
-- Name: qy_posts qy_posts_qy_post_type_fk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_posts
    ADD CONSTRAINT qy_posts_qy_post_type_fk FOREIGN KEY (post_type_id) REFERENCES public.qy_post_types(id);


--
-- TOC entry 3576 (class 2606 OID 16536)
-- Name: qy_posts qy_posts_qy_users_fk; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.qy_posts
    ADD CONSTRAINT qy_posts_qy_users_fk FOREIGN KEY (user_id) REFERENCES public.qy_users(id);


-- Completed on 2027-01-01 17:45:51

--
-- PostgreSQL database dump complete
--

\unrestrict igy7yb6RSvpBupOWLSStRClW6FkXLkp5krTT3XlmGGBp0xoVeddfayGPqbvUf1M

