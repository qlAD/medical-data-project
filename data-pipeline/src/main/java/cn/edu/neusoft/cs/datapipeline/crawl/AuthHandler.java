package cn.edu.neusoft.cs.datapipeline.crawl;

public interface AuthHandler {
    String login(String username, String password);

    void close();
}
