package com.blogwriter;

import java.nio.file.Path;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

/** 내장 Tomcat으로 이 PC에서만 열리는 개발 서버를 켭니다. JSP와 CSS는 고치고 새로고침하면 바로 바뀝니다. */
public final class DevServer {

    private DevServer() {
    }

    public static void main(String[] args) throws LifecycleException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        Tomcat tomcat = start(port);
        System.out.println("블로그작성기를 켰습니다: http://localhost:" + port + "  (끄기: Ctrl + C)");
        tomcat.getServer().await();
    }

    /** port가 0이면 비어 있는 포트를 씁니다. */
    public static Tomcat start(int port) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        // 서버를 켜 둔 채 테스트해도 섞이지 않게 작업 폴더를 포트마다 나눕니다.
        tomcat.setBaseDir(Path.of("target", "tomcat-" + port).toAbsolutePath().toString());
        tomcat.setPort(port);
        tomcat.getConnector().setProperty("address", "127.0.0.1");
        tomcat.getConnector().setThrowOnFailure(true);

        Context context = tomcat.addWebapp("", Path.of("src", "main", "webapp").toAbsolutePath().toString());
        // Maven의 exec:java는 별도 클래스 로더를 쓰므로 Tomcat 클래스를 찾을 곳을 알려 줍니다.
        context.setParentClassLoader(DevServer.class.getClassLoader());
        StandardRoot resources = new StandardRoot(context);
        resources.addPreResources(new DirResourceSet(
                resources, "/WEB-INF/classes", Path.of("target", "classes").toAbsolutePath().toString(), "/"));
        context.setResources(resources);
        tomcat.start();
        return tomcat;
    }
}
