package com.guideaut.project.artefatos.pdf;

import com.guideaut.project.artefatos.model.Persona;
import com.guideaut.project.artefatos.service.PersonaService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Geração server-side do PDF da persona (rota {@code GET /persona/{id}/pdf}).
 *
 * <p>PDF de texto real — selecionável, pesquisável e acessível a leitores de
 * tela — em vez do screenshot raster do frontend (html2canvas/jsPDF), que
 * produzia imagem não acessível e pesava no bundle do cliente.</p>
 *
 * <p>Fluxo: entidade → HTML via template Thymeleaf
 * ({@code templates/pdf/persona-pdf.html}) → openhtmltofpdf (Apache-2.0).
 * Os rótulos das opções fixas são resolvidos no idioma do cabeçalho
 * {@code Accept-Language}; texto livre é exibido como está.</p>
 */
@RequiredArgsConstructor
@Service
public class PersonaPdfService {

    @NonNull
    private PersonaService personaService;

    @NonNull
    private TemplateEngine templateEngine;

    /** Seção do PDF: título já traduzido + valores já resolvidos em rótulos. */
    public record PdfSection(String title, List<String> items) {}

    /** Conteúdo final do PDF: bytes + nome do arquivo. */
    public record PdfContent(byte[] bytes, String filename) {}

    @Transactional(readOnly = true)
    public PdfContent generate(UUID id, Authentication auth, String acceptLanguage) {
        Persona persona = personaService.findOwnedPersona(id, auth);
        boolean english = acceptLanguage != null
                && acceptLanguage.toLowerCase(Locale.ROOT).startsWith("en");

        Map<String, String> t = labels(english);

        Context context = new Context();
        context.setVariable("name", persona.getName());
        context.setVariable("age", persona.getAge());
        context.setVariable("gender", PersonaPdfI18n.resolve(persona.getGender(), english));
        context.setVariable("language", PersonaPdfI18n.resolve(persona.getLanguage(), english));
        context.setVariable("supportLevel", PersonaPdfI18n.resolve(persona.getSupportLevel(), english));
        context.setVariable("model1", "1".equals(persona.getModel()));
        context.setVariable("about", persona.getAbout() == null ? "" : persona.getAbout());
        context.setVariable("t", t);

        if ("1".equals(persona.getModel())) {
            context.setVariable("sections", List.of(
                    new PdfSection(t.get("calming"),
                            persona.getCalmante().stream().map(a -> PersonaPdfI18n.resolve(a.getDescription(), english)).toList()),
                    new PdfSection(t.get("stressful"),
                            persona.getEstressante().stream().map(a -> PersonaPdfI18n.resolve(a.getDescription(), english)).toList()),
                    new PdfSection(t.get("stereotypes"),
                            persona.getEstereotipo().stream().map(a -> PersonaPdfI18n.resolve(a.getDescription(), english)).toList()),
                    new PdfSection(t.get("social"),
                            persona.getSocial().stream().map(a -> PersonaPdfI18n.resolve(a.getDescription(), english)).toList()),
                    new PdfSection(t.get("software"),
                            persona.getSoftware().stream().map(a -> PersonaPdfI18n.resolve(a.getDescription(), english)).toList())
            ));
        }

        String html = templateEngine.process("pdf/persona-pdf", context);
        return new PdfContent(toPdf(html), buildFilename(persona.getName()));
    }

    /** Rótulos de interface do PDF, espelhando o grupo "persona" do dicionário central do frontend. */
    private static Map<String, String> labels(boolean english) {
        Map<String, String> t = new HashMap<>();
        put(t, "name", "Nome", "Name", english);
        put(t, "age", "Idade", "Age", english);
        put(t, "gender", "Gênero", "Gender", english);
        put(t, "language", "Linguagem", "Language", english);
        put(t, "supportLevel", "Nível de Suporte", "Support Level", english);
        put(t, "general", "Características Gerais", "General Characteristics", english);
        put(t, "about", "Sobre", "About", english);
        put(t, "calming", "Atividades que Acalmam", "Calming Activities", english);
        put(t, "stressful", "Atividades que Estressam", "Stressful Activities", english);
        put(t, "stereotypes", "Estereótipos ou Manias", "Stereotypes or Quirks", english);
        put(t, "social", "Aspectos Sociais", "Social Aspects", english);
        put(t, "software", "Aspectos de Software", "Software Aspects", english);
        put(t, "empty", "Nenhuma opção selecionada", "No option selected", english);
        return t;
    }

    private static void put(Map<String, String> t, String key, String pt, String en, boolean english) {
        t.put(key, english ? en : pt);
    }

    private static String buildFilename(String name) {
        String safe = name == null
                ? ""
                : name.strip()
                        .replaceAll("[^\\p{IsAlphabetic}\\p{IsDigit}\\-_ ]", "")
                        .replaceAll("\\s+", "_");
        return safe.isBlank() ? "persona.pdf" : "persona_" + safe + ".pdf";
    }

    private static byte[] toPdf(String html) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao gerar o PDF da persona!", e);
        }
    }
}
