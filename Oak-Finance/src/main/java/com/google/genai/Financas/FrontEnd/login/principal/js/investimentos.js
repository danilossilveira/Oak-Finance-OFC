document.addEventListener("DOMContentLoaded", () => {
  // ===== FAQ interativo (mantido para compatibilidade) =====
  const faqItems = document.querySelectorAll(".faq-item");
  faqItems.forEach(item => {
    const question = item.querySelector(".faq-question");
    const answer = item.querySelector(".faq-answer");
    if (question && answer) {
      question.addEventListener("click", () => {
        const isOpen = answer.style.maxHeight;
        document.querySelectorAll(".faq-answer").forEach(ans => ans.style.maxHeight = null);
        if (!isOpen) {
          answer.style.maxHeight = answer.scrollHeight + "px";
        }
      });
    }
  });

  // ===== Questionário de Perfil de Investidor =====
  const perfilForm = document.getElementById("perfilForm");
  const btnCalcularPerfil = document.getElementById("btnCalcularPerfil");
  const resultadoPerfil = document.getElementById("resultadoPerfil");

  if (perfilForm && btnCalcularPerfil && resultadoPerfil) {
    perfilForm.addEventListener("submit", function(e) {
      e.preventDefault();

      // Calcula pontuação
      const respostas = [
        parseInt(document.querySelector('input[name="q1"]:checked')?.value || "0"),
        parseInt(document.querySelector('input[name="q2"]:checked')?.value || "0"),
        parseInt(document.querySelector('input[name="q3"]:checked')?.value || "0"),
        parseInt(document.querySelector('input[name="q4"]:checked')?.value || "0")
      ];

      const totalPontos = respostas.reduce((a, b) => a + b, 0);

      // Determina perfil
      let perfil = "";
      let perfilDescricao = "";
      if (totalPontos <= 7) {
        perfil = "conservador";
        perfilDescricao = "Conservador";
      } else if (totalPontos <= 11) {
        perfil = "intermediario";
        perfilDescricao = "Intermediário";
      } else {
        perfil = "experiente";
        perfilDescricao = "Experiente";
      }

      // Exibe resultado
      resultadoPerfil.innerHTML = `
        <h3>Seu perfil de investidor é: <strong>${perfilDescricao.toUpperCase()}</strong></h3>
        <p>Pontuação total: ${totalPontos} pontos</p>
        <p>Com base na sua resposta, recomendamos investimentos de acordo com seu perfil de risco.</p>
      `;
      resultadoPerfil.classList.add("mostrar");

      // Carrega dados de investimentos para o perfil calculado
      loadInvestmentData(perfil);
    });
  }

  // Função para carregar dados dos investimentos
  async function loadInvestmentData(perfil) {
    try {
      // Carregar dados nacionais e internacionais
      const [nacionalResponse, internacionalResponse] = await Promise.all([
        fetch(`http://localhost:8080/investimentos/nacional/${perfil}`),
        fetch(`http://localhost:8080/investimentos/internacional/${perfil}`)
      ]);

      const nacionalData = await nacionalResponse.json();
      const internacionalData = await internacionalResponse.json();

      // Exibir os investimentos nos cards
      updateInvestmentCards(nacionalData, internacionalData, perfil);
    } catch (error) {
      console.error('Erro ao carregar dados de investimentos:', error);
    }
  }

  // Função para atualizar os cards de investimentos
  function updateInvestmentCards(nacionalData, internacionalData, perfil) {
    // Limpa os cards existentes
    const cardsContainer = document.querySelector('.cards');
    if (!cardsContainer) return;

    // Remove todos os cards
    const allCards = cardsContainer.querySelectorAll('.card');
    allCards.forEach(card => card.remove());

    // Adiciona título do perfil
    const title = document.createElement('h2');
    title.textContent = `Investimentos para perfil ${perfil}`;
    title.className = 'investment-title';
    cardsContainer.appendChild(title);

    // Limpa os elementos anteriores (mantendo apenas o título do perfil)
    const existingElements = cardsContainer.querySelectorAll(':not(.investment-title)');
    existingElements.forEach(el => el.remove());

    // Mostra os investimentos nacionais
    if (nacionalData && nacionalData.length > 0) {
      const nacionalSection = document.createElement('div');
      nacionalSection.className = 'investment-section';
      nacionalSection.innerHTML = `<h3>Ações Nacionais</h3>`;
      cardsContainer.appendChild(nacionalSection);

      // Container para os cards de ações nacionais
      const nacionalContainer = document.createElement('div');
      nacionalContainer.style.display = 'flex';
      nacionalContainer.style.flexWrap = 'wrap';
      nacionalContainer.style.justifyContent = 'center';
      nacionalContainer.style.gap = '2em';
      nacionalContainer.style.width = '100%';

      nacionalData.forEach(investment => {
        const card = document.createElement('div');
        card.className = 'card investment-card';
        card.innerHTML = `
          <h3>${investment.symbol}</h3>
          <p><strong>${investment.name}</strong></p>
          <p>Preço: R$${investment.price.toFixed(2)}</p>
          <p>Risco: ${investment.risk.toFixed(2)}%</p>
          <p>Abertura: R$${investment.open.toFixed(2)}</p>
          <p>Máximo: R$${investment.high.toFixed(2)}</p>
        `;
        nacionalContainer.appendChild(card);
      });

      cardsContainer.appendChild(nacionalContainer);
    } else {
      const noDataNacional = document.createElement('p');
      noDataNacional.textContent = `Nenhuma ação nacional disponível para perfil ${perfil}`;
      noDataNacional.className = 'no-data';
      cardsContainer.appendChild(noDataNacional);
    }

    // Mostra os investimentos internacionais
    if (internacionalData && internacionalData.length > 0) {
      const internacionalSection = document.createElement('div');
      internacionalSection.className = 'investment-section';
      internacionalSection.innerHTML = `<h3>Ações Internacionais</h3>`;
      cardsContainer.appendChild(internacionalSection);

      // Container para os cards de ações internacionais
      const internacionalContainer = document.createElement('div');
      internacionalContainer.style.display = 'flex';
      internacionalContainer.style.flexWrap = 'wrap';
      internacionalContainer.style.justifyContent = 'center';
      internacionalContainer.style.gap = '2em';
      internacionalContainer.style.width = '100%';

      internacionalData.forEach(investment => {
        const card = document.createElement('div');
        card.className = 'card investment-card';
        card.innerHTML = `
          <h3>${investment.symbol}</h3>
          <p><strong>${investment.name}</strong></p>
          <p>Preço: R$${investment.price.toFixed(2)}</p>
          <p>Risco: ${investment.risk.toFixed(2)}%</p>
          <p>Abertura: R$${investment.open.toFixed(2)}</p>
          <p>Máximo: R$${investment.high.toFixed(2)}</p>
        `;
        internacionalContainer.appendChild(card);
      });

      cardsContainer.appendChild(internacionalContainer);
    } else {
      const noDataInternacional = document.createElement('p');
      noDataInternacional.textContent = `Nenhuma ação internacional disponível para perfil ${perfil}`;
      noDataInternacional.className = 'no-data';
      cardsContainer.appendChild(noDataInternacional);
    }
  }
});
