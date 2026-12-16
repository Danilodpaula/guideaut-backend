package com.guideaut.project.artefatos.pdf;

import java.util.Map;

/**
 * Rótulos pt/en das opções fixas da persona, espelhando os dicionários do
 * frontend ({@code src/modules/Artifacts/i18n/persona.ts}, {@code genders.ts},
 * {@code autistic-languages.ts}).
 *
 * <p>Persistimos o <em>id</em> da opção fixa (não o texto traduzido) para que
 * os dados sejam independentes do idioma da UI — o rótulo é resolvido aqui,
 * no idioma da sessão ao gerar o PDF. Texto livre (ou legado gravado já
 * traduzido) é exibido como está.</p>
 */
final class PersonaPdfI18n {

    record Label(String pt, String en) {}

    private static final Map<String, Label> LABELS = Map.ofEntries(
            // ===== Atividades que acalmam =====
            Map.entry("calming-1", new Label("Ler um livro", "Read a book")),
            Map.entry("calming-2", new Label("Ouvir música tranquila", "Listen to calm music")),
            Map.entry("calming-3", new Label("Fazer caminhada sozinho", "Take a walk alone")),
            Map.entry("calming-4", new Label("Praticar respiração profunda", "Practice deep breathing")),
            Map.entry("calming-5", new Label("Desenhar ou colorir", "Draw or color")),

            // ===== Atividades que estressam =====
            Map.entry("stressful-1", new Label("Luzes muito fortes", "Very bright lights")),
            Map.entry("stressful-2", new Label("Muito barulho", "Loud noise")),
            Map.entry("stressful-3", new Label("Muita gente ao redor", "Crowded places")),
            Map.entry("stressful-4", new Label("Ficar parado por muito tempo", "Standing still for long periods")),
            Map.entry("stressful-5", new Label("Ambientes desorganizados", "Disorganized environments")),

            // ===== Estereótipos ou manias =====
            Map.entry("stereotypes-1", new Label("Sensível à luz", "Sensitive to light")),
            Map.entry("stereotypes-2", new Label("Sensível ao som", "Sensitive to noise")),
            Map.entry("stereotypes-3", new Label("Sensível ao toque", "Sensitive to touch")),
            Map.entry("stereotypes-4", new Label("Sensível a cheiros fortes", "Sensitive to strong smells")),
            Map.entry("stereotypes-5", new Label("Sensível a texturas", "Sensitive to textures")),

            // ===== Aspectos sociais =====
            Map.entry("social-1", new Label("Gosta de festas", "Enjoys parties")),
            Map.entry("social-2", new Label("Prefere sair com amigos", "Likes going out with friends")),
            Map.entry("social-3", new Label("Gosta de conversar", "Likes to chat")),
            Map.entry("social-4", new Label("Gosta de ajudar os outros", "Likes helping others")),
            Map.entry("social-5", new Label("Prefere pequenos grupos", "Prefers small groups")),

            // ===== Aspectos de software =====
            Map.entry("software-1", new Label("Gosta de jogos digitais", "Likes digital games")),
            Map.entry("software-2", new Label("Usa redes sociais com frequência", "Frequently uses social media")),
            Map.entry("software-3", new Label("Usa apps de música", "Uses music apps")),
            Map.entry("software-4", new Label("Usa apps de leitura", "Uses reading apps")),
            Map.entry("software-5", new Label("Gosta de apps educativos", "Enjoys educational apps")),

            // ===== Gênero (genders.ts) =====
            Map.entry("male", new Label("Masculino", "Male")),
            Map.entry("female", new Label("Feminino", "Female")),
            Map.entry("non-binary", new Label("Não-binário", "Non-binary")),
            Map.entry("prefer-not-to-say", new Label("Prefiro não informar", "Prefer not to say")),
            Map.entry("other", new Label("Outro", "Other")),

            // ===== Linguagem (autistic-languages.ts) =====
            Map.entry("nonverbal", new Label("Não verbal", "Nonverbal")),
            Map.entry("verbal", new Label("Verbal", "Verbal")),
            Map.entry("echolalic", new Label("Verbal Ecolálica", "Echolalic Verbal")),

            // ===== Nível de suporte (mesma redação do frontend, issue #46) =====
            Map.entry("1", new Label("Nível 1 — Apoio pontual", "Level 1 — Occasional support")),
            Map.entry("2", new Label("Nível 2 — Apoio substancial", "Level 2 — Substantial support")),
            Map.entry("3", new Label("Nível 3 — Apoio muito substancial", "Level 3 — Very substantial support"))
    );

    private PersonaPdfI18n() {}

    /**
     * Resolve o rótulo de um valor gravado. Opções fixas são traduzidas pelo
     * id; texto livre (ou legado) volta como está.
     */
    static String resolve(String value, boolean english) {
        if (value == null) {
            return "";
        }
        Label label = LABELS.get(value);
        if (label == null) {
            return value;
        }
        return english ? label.en() : label.pt();
    }
}
