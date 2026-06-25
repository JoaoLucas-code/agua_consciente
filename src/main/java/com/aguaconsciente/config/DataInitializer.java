package com.aguaconsciente.config;

import com.aguaconsciente.entity.*;
import com.aguaconsciente.repository.*;
import com.aguaconsciente.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final UserService userService;
    private final DicaRepository dicaRepository;
    private final ConteudoEducativoRepository conteudoRepo;
    private final MensagemComunidadeRepository msgRepo;

    @Bean
    public CommandLineRunner seedDatabase() {
        return args -> {
            log.info("Inicializando banco de dados...");

            // ===== ADMIN =====
            if (!userService.existsByEmail("admin@aguaconsciente.com.br")) {
                userService.createAdmin("Administrador", "admin@aguaconsciente.com.br", "admin123");
                log.info("✅ Admin criado: admin@aguaconsciente.com.br / admin123");
            }

            // ===== USUARIO DEMO =====
            if (!userService.existsByEmail("demo@aguaconsciente.com.br")) {
                userService.createUser("Usuário Demo", "demo@aguaconsciente.com.br", "demo123");
                log.info("✅ Usuário Demo criado: demo@aguaconsciente.com.br / demo123");
            }

            // ===== DICAS =====
            if (dicaRepository.count() == 0) {
                criarDicas();
                log.info("✅ Dicas criadas (7 dicas de irrigação)");
            }

            // ===== CONTEUDOS =====
            if (conteudoRepo.count() == 0) {
                criarConteudos();
                log.info("✅ Conteúdos educativos criados (5 conteúdos de irrigação)");
            }

            log.info("✅ Banco de dados pronto!");
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            log.info("🔐 CREDENCIAIS DE ACESSO:");
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            log.info("👤 ADMINISTRADOR: admin@aguaconsciente.com.br / admin123");
            log.info("👤 DEMO USER:     demo@aguaconsciente.com.br / demo123");
            log.info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        };
    }

    private void criarDicas() {
        String[][] dicas = {
            {"Reaproveitamento de Água da Chuva", "Colete água da chuva para irrigação de plantas e hortas",
             "Instale um sistema simples de coleta de água da chuva usando calhas e um reservatório. Essa água pode ser usada para regar plantas, hortas e até para irrigação de cultivos, reduzindo em até 50% o consumo de água potável em sua propriedade.", "WATER", "INFO", "CAPTACAO_REUSO"},
            {"Irrigação Inteligente por Gotejamento", "Irrigue plantas no início da manhã ou fim da tarde com gotejadores",
             "Use um sistema de irrigação por gotejamento (drip irrigation) que entrega água diretamente às raízes das plantas. Irriguem no início da manhã ou final da tarde para reduzir evaporação em até 50%. O gotejamento consome até 70% menos água que mangueiras manuais.", "SEEDLING", "SUCCESS", "SISTEMAS_IRRIGACAO"},
            {"Plantas Nativas para Irrigação Eficiente", "Plante espécies nativas que precisam de menos agua para irrigar",
             "Espécies nativas da sua região são adaptadas ao clima local e precisam de muito menos água para sobreviver. Substitua gradualmente plantas exóticas por nativas e veja seu consumo de água na irrigação cair significativamente. Isso é ideal para hortas e jardins produtivos.", "SEEDLING", "SUCCESS", "HORTA_CULTIVOS"},
            {"Irrigação Eficiente com Sensor de Umidade", "Monitore o solo para irrigar apenas quando necessário",
             "Use sensores de umidade do solo para saber exatamente quando irrigar suas plantas. Isso evita o desperdício de água por excesso de irrigação. Irrigue quando os primeiros 5cm do solo estiverem secos. Essa prática reduz consumo em até 40% e mantém as plantas mais saudáveis.", "CHART_LINE", "SECONDARY", "SENSORES_AUTOMACAO"},
            {"Cobertura Morta (Mulch) para Reter Água", "Aplique mulch ao redor das plantas para reduzir irrigação",
             "Use cobertura morta (palha, serragem ou casca de árvore) ao redor das plantas da sua horta. Isso reduz a evaporação da água do solo em até 70%, diminuindo significativamente a necessidade de irrigação. A cobertura também mantém o solo mais frio e melhora sua estrutura.", "LEAF", "SUCCESS", "PRATICAS_SUSTENTAVEIS"},
            {"Sistemas de Irrigação por Aspersão Eficiente", "Use microaspersores para economia em irrigação",
             "Sistemas de irrigação por aspersão ou microaspersão são mais eficientes que mangueiras manuais. A microaspersão oferece 82% de eficiência versus 50% da mangueira. Ela distribui água em gotas pequenas reduzindo evaporação e desperdício. Ideal para hortas e plantações em geral.", "WATER", "SUCCESS", "SISTEMAS_IRRIGACAO"},
            {"Horário de Irrigação Otimizado", "Irrigue entre 4-6h da manhã ou 17-19h da tarde",
             "O horário de irrigação é crucial para economia de água. Evite irrigar entre 10h e 16h quando a evaporação é máxima. Irriguem entre 4-6h da manhã ou 17-19h da tarde. Nesses horários você pode economizar até 50% de água mantendo suas plantas e cultivos igualmente saudáveis.", "LIGHTBULB", "PRIMARY", "EFICIENCIA_AGUA"},
            {"Manutenção Regular de Sistemas de Irrigação", "Limpe e verifique gotejadores e tubulações regularmente",
             "Um sistema de irrigação mal mantido perde até 30% da água por entupimentos e vazamentos. Limpe os gotejadores mensalmente, verifique tubulações e repare vazamentos imediatamente. Use água filtrada para evitar entupimentos. Manutenção regular garante eficiência máxima e economia de água.", "WRENCH", "WARNING", "MANUTENCAO"},
            {"Evapotranspiração: Entenda o Consumo de Água", "Ajuste irrigação conforme clima da sua região",
             "A evapotranspiração (ET₀) varia por clima. Regiões frias precisam de menos água (2.5mm/dia), enquanto semiáridas precisam de mais (8mm/dia). Calcule a necessidade real de água conforme seu clima para não desperdiçar. Aplicativos e calculadoras ajudam nesse cálculo com precisão.", "THERMOMETER", "INFO", "CLIMA_REGIAO"},
        };

        for (String[] d : dicas) {
            Dica dica = new Dica();
            dica.setTitulo(d[0]);
            dica.setDescricao(d[1]);
            dica.setConteudo(d[2]);
            dica.setIcone(Dica.IconeFontAwesome.valueOf(d[3]));
            dica.setCorBadge(Dica.CorBadge.valueOf(d[4]));
            dica.setCategoria(Dica.Categoria.valueOf(d[5]));
            dica.setAtiva(true);
            dica.setCurtidas((long)(Math.random() * 200));
            dicaRepository.save(dica);
        }
    }

    private void criarConteudos() {
        ConteudoEducativo c1 = new ConteudoEducativo();
        c1.setTitulo("Princípios Básicos de Irrigação Eficiente");
        c1.setDescricao("Aprenda os fundamentos de sistemas de irrigação para economizar água em sua horta ou plantação.");
        c1.setConteudo("A irrigação eficiente é fundamental para economizar água enquanto mantém sua horta ou plantação produtiva. Existem vários sistemas disponíveis, cada um com suas vantagens e limitações:\n\n1. GOTEJAMENTO (90% eficiência): Água é entregue diretamente às raízes através de tubos perfurados. Muito econômico e reduz doenças pois não molha folhas.\n\n2. MICROASPERSÃO (82% eficiência): Gotas pequenas são distribuídas sobre as plantas. Bom equilíbrio entre economia e cobertura.\n\n3. ASPERSÃO CONVENCIONAL (70% eficiência): Simula chuva natural. Sofre influência de vento e evaporação.\n\n4. IRRIGAÇÃO POR SUPERFÍCIE (55% eficiência): Água escoa entre as plantas. Perdas altas por evaporação e escoamento.\n\n5. MANGUEIRA MANUAL (50% eficiência): Controle manual, mas muito desperdício devido a evaporação e aplicação desigual.\n\nA escolha correta do sistema pode economizar até 40% de água em relação aos sistemas menos eficientes!");
        c1.setNivel(ConteudoEducativo.Nivel.BASICO);
        c1.setTempoLeitura(10);
        c1.setAtivo(true);
        c1.setVideoUrl("https://www.youtube.com/watch?v=oFbdBBPCXRY");
        conteudoRepo.save(c1);

        ConteudoEducativo c2 = new ConteudoEducativo();
        c2.setTitulo("Evapotranspiração (ET₀) e Sua Importância para Irrigação");
        c2.setDescricao("Entenda como calcular a necessidade de água de suas plantas baseado em dados científicos de evapotranspiração.");
        c2.setConteudo("A evapotranspiração (ET₀) é a quantidade de água que evapora do solo e é transpirada pelas plantas. É um conceito essencial para calcular a irrigação necessária.\n\nET₀ varia conforme o clima:\n- Região Fria (Sul - SC, RS): 2.5 mm/dia\n- Região Temperada (Sudeste - SP, MG): 4.5 mm/dia\n- Região Tropical (Nordeste, Centro-Oeste): 6.0 mm/dia\n- Semiárido (Caatinga): 8.0 mm/dia\n\nO Coeficiente de Cultura (Kc) varia por tipo de cultivo (alface: 0.7, tomate: 0.95, banana: 1.0, etc).\n\nA fórmula é: CONSUMO (L/dia) = ET₀ × Kc × Área(m²) × 10 / Eficiência(%)\n\nCompreender isso permite calcular com precisão quanto de água sua horta ou cultivo realmente precisa!");
        c2.setNivel(ConteudoEducativo.Nivel.INTERMEDIARIO);
        c2.setTempoLeitura(8);
        c2.setAtivo(true);
        conteudoRepo.save(c2);

        ConteudoEducativo c3 = new ConteudoEducativo();
        c3.setTitulo("Sistemas de Captação e Reuso de Água da Chuva para Irrigação");
        c3.setDescricao("Guia prático para instalar um sistema residencial de captação e reuso de água pluvial em sua propriedade.");
        c3.setConteudo("Captar água da chuva é uma das estratégias mais eficazes para reduzir o consumo de água potável em irrigação. Um sistema básico consiste em:\n\n1. COLETA: Calhas e rufos no telhado para colectar água\n2. CONDUÇÃO: Canos de descida até o reservatório\n3. FILTRAGEM: Filtro de autolimpeza (first-flush) para descartar a primeira água que lava o telhado\n4. ARMAZENAMENTO: Reservatório de armazenamento (500L a 10.000L depende do tamanho do telhado)\n5. DISTRIBUIÇÃO: Sistema de bombeamento ou distribuição por gravidade para irrigar\n\nEssa água captada, sem tratamento adicional, pode ser usada para irrigação de jardins e hortas, lavagem de calçadas e alimentação de bacias sanitárias. Com tratamento simples (filtração e cloração), pode ser usada para lavagem de roupas e até cultivos específicos.\n\nO investimento médio para um sistema residencial básico varia de R$1.500 a R$5.000, com retorno em 2 a 5 anos dependendo do volume de chuva na região e do valor da água local.");
        c3.setNivel(ConteudoEducativo.Nivel.INTERMEDIARIO);
        c3.setTempoLeitura(12);
        c3.setAtivo(true);
        conteudoRepo.save(c3);

        ConteudoEducativo c4 = new ConteudoEducativo();
        c4.setTitulo("Agricultura e Pegada Hídrica: Cultivos com Menor Consumo de Água");
        c4.setDescricao("Descubra quais cultivos consomem menos água e como fazer escolhas eficientes para sua horta ou plantação.");
        c4.setConteudo("A agricultura é responsável por aproximadamente 70% do consumo global de água doce. A escolha dos cultivos que você irriga tem impacto direto e significativo nos recursos hídricos do planeta.\n\nConsumo de água de diferentes cultivos (por ciclo completo):\n- Cebola: Requer pouca água (Kc=0.6) - ótima escolha para regiões secas\n- Alface e Coentro: Baixo consumo (Kc=0.7) - ciclo muito curto\n- Cenoura e Brócolis: Consumo médio-baixo (Kc=0.7-0.78)\n- Tomate: Demanda média de água (Kc=0.95) - muito popular em hortas\n- Pimentão: Demanda média (Kc=0.9)\n- Banana: Alta demanda (Kc=1.0) - requer boa irrigação\n- Arroz: Máximo consumo de água (Kc=1.1) - necessita saturação do solo\n\nPara irrigação eficiente, prefira cultivos com Kc menor (alface, cebola, cenoura) se a água é escassa. Combine com sistemas de gotejamento para economizar ainda mais!");
        c4.setNivel(ConteudoEducativo.Nivel.INTERMEDIARIO);
        c4.setTempoLeitura(10);
        c4.setAtivo(true);
        conteudoRepo.save(c4);

        ConteudoEducativo c5 = new ConteudoEducativo();
        c5.setTitulo("Tecnologias Avançadas de Irrigação: Automatização Inteligente");
        c5.setDescricao("As tecnologias mais avançadas disponíveis para irrigação eficiente, automatizada e inteligente.");
        c5.setConteudo("As tecnologias modernas de irrigação permitem otimizar significativamente o consumo de água. As principais inovações incluem:\n\n1. SENSORES DE UMIDADE DO SOLO: Medem a umidade em tempo real e ativam irrigação apenas quando necessário. Reduzem consumo em até 40%.\n\n2. CONTROLADORES INTELIGENTES (IoT): Conectados via WiFi/Internet, permitem controlar irrigação remotamente pelo celular. Consideram previsões de chuva e ajustam automaticamente.\n\n3. GOTEJAMENTO COM DRIP TAPE: Mangueiras com gotejadores integrados, muito econômicas e duráveis. Ideais para grandes áreas.\n\n4. IRRIGAÇÃO POR DEFICIÊNCIA CONTROLADA: Aplica água estrategicamente apenas no período crítico do cultivo. Reduz consumo sem prejudicar produção.\n\n5. TRATAMENTO E REUSO DE ÁGUA CINZA: Reutilizar água de chuveiros e pias para irrigação (após filtragem básica). Reduz consumo de água potável em até 40%.\n\n6. MULCHING INTELIGENTE: Coberturas plásticas ou biológicas que reduzem evaporação drasticamente. Especial para climas áridos.\n\n7. SISTEMAS DE FERTIRRIGAÇÃO: Combinam irrigação com fertili­zantes. Reduzem desperdício de nutrientes e água pois aplicam tudo de forma equilibrada.\n\nEssas tecnologias representam o futuro da agricultura sustentável e são cada vez mais acessíveis!");
        c5.setNivel(ConteudoEducativo.Nivel.AVANCADO);
        c5.setTempoLeitura(15);
        c5.setAtivo(true);
        conteudoRepo.save(c5);
    }

    private void criarMensagens() {
        var joao = userService.findByEmail("joao@email.com");
        var maria = userService.findByEmail("maria@email.com");
        var demo = userService.findByEmail("demo@email.com");

        String[][] mensagens = {
            {"joao@email.com", "Pessoal, comecei a usar a calculadora de irrigação do app e descobri que minha horta consume 30% mais agua do que otimizado. Vamos implementar gotejamento!"},
            {"maria@email.com", "Ótima ideia João! Eu instalei um sistema de gotejamento mês passado e já reduzi meu consumo em 40%. Recomendo muito!"},
            {"demo@email.com", "Que legal! Alguém tem dica de horário para irrigar a horta? Moro em SP e tá muito seco."},
            {"joao@email.com", "De preferência de madrugada, entre 4-6h, ou no entardecer depois das 17h. Evita evaporação máxima e as plantas absorvem melhor!"},
            {"maria@email.com", "Além disso, usa gotejadores se puder. Economiza até 70% de agua comparado à mangueira. Custo inicial é baixo e o retorno é rápido 💧"},
        };

        for (String[] m : mensagens) {
            userService.findByEmail(m[0]).ifPresent(user -> {
                MensagemComunidade msg = new MensagemComunidade();
                msg.setUser(user);
                msg.setConteudo(m[1]);
                msg.setAtiva(true);
                msgRepo.save(msg);
            });
        }
    }
}