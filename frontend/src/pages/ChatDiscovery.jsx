import { useState, useRef, useEffect } from 'react';
import { discoveryApi } from '../services/api';

export default function ChatDiscovery() {
  const [messages, setMessages] = useState([
    { role: 'assistant', content: 'Hi there! I am your Swiggy AI Shopping Assistant. Looking to try something new today? Tell me what you usually like!' }
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const messagesEndRef = useRef(null);

  // Demo user ID hardcoded for chat
  const userId = 1;

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  const sendMessage = async (e) => {
    e.preventDefault();
    if (!input.trim()) return;

    const userMsg = { role: 'user', content: input };
    const newMessages = [...messages, userMsg];
    setMessages(newMessages);
    setInput('');
    setLoading(true);

    try {
      const response = await discoveryApi.sendChatMessage({
        userId,
        messages: newMessages
      });
      
      setMessages([...newMessages, { role: 'assistant', content: response.data.reply }]);
    } catch (err) {
      setMessages([...newMessages, { role: 'assistant', content: "Oops, something went wrong. Let's try that again!" }]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="p-8 max-w-3xl mx-auto h-[calc(100vh-80px)] flex flex-col">
      <div className="mb-6">
        <h1 className="text-3xl font-bold text-swiggy-dark">AI Chat Assistant</h1>
        <p className="text-gray-600">Discover new products through conversation.</p>
      </div>
      
      <div className="glass-card flex-grow flex flex-col overflow-hidden">
        <div className="flex-grow overflow-y-auto p-6 space-y-4">
          {messages.map((msg, idx) => (
            <div key={idx} className={`flex ${msg.role === 'user' ? 'justify-end' : 'justify-start'}`}>
              <div className={`max-w-[75%] rounded-2xl p-4 ${
                msg.role === 'user' 
                  ? 'bg-swiggy-primary text-white rounded-br-none' 
                  : 'bg-white text-gray-800 rounded-bl-none shadow-sm'
              }`}>
                {msg.content}
              </div>
            </div>
          ))}
          {loading && (
            <div className="flex justify-start">
              <div className="bg-white text-gray-500 rounded-2xl rounded-bl-none p-4 shadow-sm animate-pulse">
                Thinking...
              </div>
            </div>
          )}
          <div ref={messagesEndRef} />
        </div>
        
        <div className="p-4 bg-white/50 border-t border-gray-100">
          <form onSubmit={sendMessage} className="flex gap-2">
            <input 
              type="text" 
              value={input}
              onChange={e => setInput(e.target.value)}
              placeholder="Ask me for recommendations..."
              className="flex-grow p-3 rounded-xl border border-gray-200 focus:outline-none focus:border-swiggy-primary bg-white"
              disabled={loading}
            />
            <button 
              type="submit" 
              disabled={loading || !input.trim()}
              className="bg-swiggy-dark text-white px-6 py-3 rounded-xl font-bold hover:bg-black disabled:opacity-50 transition-colors"
            >
              Send
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
