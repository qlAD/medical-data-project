package cn.edu.neusoft.cs.datapipeline.crawl;

import org.jsoup.nodes.Document;

public interface WebClient {
    Document fetch(String url);

    void setJwtCookie(String jwt);
}
