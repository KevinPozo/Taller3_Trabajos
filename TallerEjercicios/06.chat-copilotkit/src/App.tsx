import { CopilotKitProvider, CopilotChat, HttpAgent } from "@copilotkit/react-core/v2";
import "@copilotkit/react-core/v2/styles.css";

const agente = new HttpAgent({ url: "http://localhost:8090/agent" });

const LABELS_ES = {
  chatInputPlaceholder: "Escribe tu mensaje...",
  welcomeMessageText: "Hola soy tu asistente virtual. En qué puedo ayudarte hoy?",
  chatDisclaimerText: "Este chat es solo para fines de demostración. No compartas información sensible",
  modalHeaderTitle: "Asistente Virtual"
}

function App() {
  return (
    <CopilotKitProvider selfManagedAgents={{ default: agente }}>
      <div style={{height: "100hv"}}>
        <CopilotChat labels={LABELS_ES}/>
      </div>
    </CopilotKitProvider>
  );
}

export default App;
