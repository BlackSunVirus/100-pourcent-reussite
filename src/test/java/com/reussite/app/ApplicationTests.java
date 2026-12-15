package com.reussite.app;

import com.reussite.app.dto.ArticleForm;
import com.reussite.app.model.Article;
import com.reussite.app.model.StatutArticle;
import com.reussite.app.model.Tag;
import com.reussite.app.repository.ArticleRepository;
import com.reussite.app.repository.TagRepository;
import com.reussite.app.service.ArticleService;
import com.reussite.app.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "desktop.system-tray.enabled=false",
        "desktop.open-browser-on-start=false",
        "spring.datasource.url=jdbc:h2:mem:application-tests;DB_CLOSE_DELAY=-1",
        "journal.donnees-demo=false"
})
class ApplicationTests {

    @Autowired
    private ArticleRepository articles;

    @Autowired
    private TagRepository tags;

    @Autowired
    private ArticleService articleService;

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext applicationContext;

    @MockitoBean
    private NotificationService notificationService;

    @BeforeEach
    void autoriserLesRequetesDeTest() {
        when(notificationService.isConfigured()).thenReturn(true);
        mockMvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void findsArticlesByCreationDateAndLoadsTheirTags() {
        LocalDate dateCreation = LocalDate.of(2026, 12, 15);
        Tag tag = tags.saveAndFlush(new Tag("Révisions"));
        Article article = new Article("Réviser efficacement");
        article.setDateCreation(dateCreation);
        article.ajouterTag(tag);
        articles.save(article);

        Article autreMois = new Article("Un autre article");
        autreMois.setDateCreation(LocalDate.of(2027, 1, 1));
        articles.save(autreMois);

        List<Article> resultats = articles.findByDateCreationBetweenOrderByDateCreationDescIdDesc(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertThat(resultats).extracting(Article::getTitre).containsExactly("Réviser efficacement");
        assertThat(resultats.get(0).getTags()).extracting(Tag::getLibelle).containsExactly("Révisions");
    }

    @Test
    @Transactional
    void createsTaggedArticleAndCanFilterItByTag() {
        ArticleForm form = new ArticleForm();
        form.setTitre("Notes Spring");
        form.setDescriptionCourte("Résumé de l’article");
        form.setDescription("<p>Contenu <strong>utile</strong></p><img src=\"data:image/png;base64,iVBORw0KGgo=\"><script>alert('x')</script>");
        form.setTags(List.of("Spring", "spring"));

        Article article = articleService.enregistrer(form, StatutArticle.PUBLIE);

        assertThat(article.getStatut()).isEqualTo(StatutArticle.PUBLIE);
        assertThat(article.getDescription()).contains("Contenu", "utile", "data:image/png;base64")
                .doesNotContain("script", "alert");
        assertThat(article.getTags()).extracting(Tag::getLibelle).containsExactly("Spring");
        assertThat(articleService.tous("SPRING")).extracting(Article::getId).contains(article.getId());
    }

    @Test
    @Transactional
    void allowsSavingAnEmptyDraftButRequiresContentForPublication() {
        ArticleForm form = new ArticleForm();
        form.setTitre("Brouillon de notes");

        Article article = articleService.enregistrer(form, StatutArticle.BROUILLON);

        assertThat(article.getStatut()).isEqualTo(StatutArticle.BROUILLON);
        assertThat(article.getDescription()).isEmpty();
        assertThatThrownBy(() -> articleService.enregistrer(form, StatutArticle.PUBLIE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("contenu de l'article");
    }

    @Test
    void rendersArticleFormAndBlogPages() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/articles/nouveau"))
                .andExpect(status().isOk())
                .andExpect(view().name("formulaire-article"));

        mockMvc.perform(MockMvcRequestBuilders.get("/articles"))
                .andExpect(status().isOk())
                .andExpect(view().name("articles"));
    }

    @Test
    void rendersSettingsWithTagManagementAndQuickStatistics() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/reglages"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tags des articles")));

        mockMvc.perform(MockMvcRequestBuilders.get("/statistiques"))
                .andExpect(status().isOk())
                .andExpect(view().name("statistiques"))
                .andExpect(content().string(containsString("Ta régularité")))
                .andExpect(content().string(containsString("Série de 0 jours")));
    }

    @Test
    @Transactional
    void deletingTagAlsoRemovesItFromAssociatedArticles() throws Exception {
        Tag tag = tags.saveAndFlush(new Tag("À supprimer"));
        Article article = new Article("Article avec un tag");
        article.ajouterTag(tag);
        Article savedArticle = articles.saveAndFlush(article);

        mockMvc.perform(MockMvcRequestBuilders.post("/reglages/tags/{id}/supprimer", tag.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/reglages"));

        assertThat(tags.findById(tag.getId())).isEmpty();
        assertThat(articles.findById(savedArticle.getId()).orElseThrow().getTags()).isEmpty();
    }

    @Test
    void sanitizesEditorHtmlWhenValidationFails() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.multipart("/articles")
                        .param("titre", "")
                        .param("description", "<p>Texte</p><img src=x onerror=alert(1)>")
                        .param("action", "publier"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("onerror"))));
    }

    @Test
    void submitsArticleAndRendersItsDetail() throws Exception {
        String redirection = mockMvc.perform(MockMvcRequestBuilders.multipart("/articles")
                        .param("titre", "Article depuis le formulaire")
                        .param("description", "<p>Corps de l’article</p>")
                        .param("tags", "MockMvc")
                        .param("action", "publier"))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();

        assertThat(redirection).startsWith("/articles/");
        mockMvc.perform(MockMvcRequestBuilders.get(redirection))
                .andExpect(status().isOk())
                .andExpect(view().name("article-detail"));

        Article article = articles.findById(Long.valueOf(redirection.substring(redirection.lastIndexOf('/') + 1)))
                .orElseThrow();
        mockMvc.perform(MockMvcRequestBuilders.get("/articles"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Article depuis le formulaire")));
        mockMvc.perform(MockMvcRequestBuilders.get("/historique")
                        .param("date", article.getDateCreation().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("historique"))
                .andExpect(content().string(containsString("Corps de l’article")));
    }

}
