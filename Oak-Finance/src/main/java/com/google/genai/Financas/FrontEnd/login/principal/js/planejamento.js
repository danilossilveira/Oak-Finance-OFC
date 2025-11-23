document.addEventListener("DOMContentLoaded", () => {
  const chatForm = document.getElementById("chatForm");
  const chatInput = document.getElementById("chatInput");
  const chatWindow = document.getElementById("chatWindow");
  const sendPDFButton = document.getElementById("sendPDF");
  const pdfViewer = document.getElementById("pdfViewer");
  const pdfFrame = document.getElementById("pdfFrame");
  const dropZone = document.getElementById("dropZone");
  const fileInput = document.getElementById("fileInput");

  window.addEventListener("scroll", function() {
    const header = document.querySelector("header");
    if (window.scrollY > 50) {   // se descer mais de 50px
      header.classList.add("minimized");
    } else {
      header.classList.remove("minimized");
    }
  });


  // ===== Função para adicionar mensagens ao chat =====
  function addMessage(content, sender = "user", isHTML = false) {
    const msg = document.createElement("div");
    msg.classList.add("message", sender);
    msg.innerHTML = isHTML ? content : content;
    chatWindow.appendChild(msg);
    chatWindow.scrollTop = chatWindow.scrollHeight;
  }

  // ===== Resposta da IA real =====
  async function aiResponse(userText) {
    try {
      const response = await fetch("http://localhost:8080/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message: userText })
      });
      const result = await response.text();
      addMessage(result, "system");
    } catch (error) {
      addMessage("🤖 Erro ao processar sua mensagem. Tente novamente.", "system");
    }
  }

  // ===== Evento de envio do chat =====
  chatForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const text = chatInput.value.trim();
    if (!text) return;
    addMessage(text, "user");
    chatInput.value = "";
    aiResponse(text);
  });

  // ===== Função para enviar PDF para o backend =====
  async function uploadPDF(file) {
    const formData = new FormData();
    formData.append("file", file);

    try {
      addMessage(`📁 Enviando ${file.name} para análise...`, "system");

      const response = await fetch("http://localhost:8080/extratos/upload", {
        method: "POST",
        body: formData
      });

      const result = await response.text();

      if (response.ok) {
        addMessage(result, "system");
        // Mostra resultado da IA no chat
        addMessage("📊 Análise completa! Aqui estão as principais informações:", "system");
        addMessage(result, "system");
      } else {
        addMessage(`❌ Erro ao processar o PDF: ${result}`, "system");
      }
    } catch (error) {
      addMessage(`❌ Erro de conexão: ${error.message}`, "system");
    }
  }

  // ===== Função para lidar com múltiplos PDFs =====
  function handleFiles(files) {
    Array.from(files).forEach(file => {
      if (file.type === "application/pdf") {
        // Envia o PDF para o backend
        uploadPDF(file);

        // Mostra preview no visualizador principal
        const reader = new FileReader();
        reader.onload = () => {
          pdfFrame.src = reader.result;
          pdfViewer.style.display = "block";
        };
        reader.readAsDataURL(file);
      } else {
        alert("Por favor, envie apenas arquivos PDF.");
      }
    });
  }

  // ===== Drag & Drop =====
  dropZone.addEventListener("click", () => fileInput.click());

  dropZone.addEventListener("dragover", (e) => {
    e.preventDefault();
    dropZone.classList.add("dragover");
  });

  dropZone.addEventListener("dragleave", () => {
    dropZone.classList.remove("dragover");
  });

  dropZone.addEventListener("drop", (e) => {
    e.preventDefault();
    dropZone.classList.remove("dragover");
    handleFiles(e.dataTransfer.files);
  });

  fileInput.addEventListener("change", (e) => {
    handleFiles(e.target.files);
  });

  // ===== Enviar PDFs como mensagens no chat =====
  sendPDFButton.addEventListener("click", () => {
    // O upload agora é feito diretamente quando o arquivo é selecionado
    addMessage("📁 Por favor, selecione um PDF para enviar.", "system");
  });

  // ===== Se já houver PDFs salvos, mostrar último no viewer =====
  const savedPDFs = JSON.parse(localStorage.getItem("uploadedPDFs")) || [];
  if (savedPDFs.length > 0) {
    pdfFrame.src = savedPDFs[savedPDFs.length - 1]; // mostra o último
    pdfViewer.style.display = "block";
  }
});

document.addEventListener("DOMContentLoaded", () => {
  const globalOverlay = document.getElementById("globalDropOverlay");
  const fileInput = document.getElementById("fileInput"); // já existente
  const dropZone = document.getElementById("dropZone");   // já existente

  // Mostrar overlay quando arrastar arquivos
  window.addEventListener("dragover", (e) => {
    e.preventDefault();
    globalOverlay.style.display = "flex";
  });

  // Esconder overlay quando sair da janela
  window.addEventListener("dragleave", (e) => {
    if (e.relatedTarget === null) {
      globalOverlay.style.display = "none";
    }
  });

  // Soltar arquivo em qualquer lugar da página
  window.addEventListener("drop", (e) => {
    e.preventDefault();
    globalOverlay.style.display = "none";

    if (e.dataTransfer.files.length > 0) {
      const files = e.dataTransfer.files;
      // Reaproveita função existente para lidar com PDFs
      handleFiles(files);
    }
  });

  // Função auxiliar para lidar com arquivos (movida para escopo global)
  function handleFiles(files) {
    Array.from(files).forEach(file => {
      if (file.type === "application/pdf") {
        // Envia o PDF para o backend
        uploadPDF(file);

        // Mostra preview no visualizador principal
        const reader = new FileReader();
        reader.onload = () => {
          pdfFrame.src = reader.result;
          pdfViewer.style.display = "block";
        };
        reader.readAsDataURL(file);
      } else {
        alert("Por favor, envie apenas arquivos PDF.");
      }
    });
  }

  // Função para upload de PDFs (também global)
  async function uploadPDF(file) {
    const formData = new FormData();
    formData.append("file", file);

    try {
      addMessage(`📁 Enviando ${file.name} para análise...`, "system");

      const response = await fetch("http://localhost:8080/extratos/upload", {
        method: "POST",
        body: formData
      });

      const result = await response.text();

      if (response.ok) {
        addMessage(result, "system");
        // Mostra resultado da IA no chat
        addMessage("📊 Análise completa! Aqui estão as principais informações:", "system");
        addMessage(result, "system");
      } else {
        addMessage(`❌ Erro ao processar o PDF: ${result}`, "system");
      }
    } catch (error) {
      addMessage(`❌ Erro de conexão: ${error.message}`, "system");
    }
  }

  // Função para adicionar mensagens (também global)
  function addMessage(content, sender = "user", isHTML = false) {
    const chatWindow = document.getElementById("chatWindow");
    if (!chatWindow) return;

    const msg = document.createElement("div");
    msg.classList.add("message", sender);
    msg.innerHTML = isHTML ? content : content;
    chatWindow.appendChild(msg);
    chatWindow.scrollTop = chatWindow.scrollHeight;
  }
});

