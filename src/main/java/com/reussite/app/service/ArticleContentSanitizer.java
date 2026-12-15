package com.reussite.app.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class ArticleContentSanitizer {

    private static final Pattern IMAGE_DATA_URI = Pattern.compile(
            "(?i)^data:image/(png|jpe?g|gif|webp);base64,[a-z0-9+/]+={0,2}$");
    private static final int MAX_IMAGE_DATA_URI_LENGTH = 7 * 1024 * 1024;
    private static final Safelist ARTICLE_CONTENT = Safelist.relaxed()
            .addTags("h2", "h3", "pre", "code", "u", "s")
            .addAttributes("img", "alt", "title")
            .addProtocols("img", "src", "http", "https", "data");

    public String nettoyer(String contenu) {
        if (contenu == null || contenu.isBlank()) return "";
        Document document = Jsoup.parseBodyFragment(contenu);
        for (Element image : document.select("img[src^=data:]")) {
            String source = image.attr("src");
            if (source.length() > MAX_IMAGE_DATA_URI_LENGTH || !IMAGE_DATA_URI.matcher(source).matches()) {
                image.removeAttr("src");
            }
        }
        return Jsoup.clean(document.body().html(), ARTICLE_CONTENT);
    }

    public boolean estVide(String contenu) {
        return texte(nettoyer(contenu)).isBlank();
    }

    public String texte(String contenu) {
        if (contenu == null || contenu.isBlank()) return "";
        return Jsoup.parseBodyFragment(contenu).text().replace('\u00a0', ' ').strip();
    }
}