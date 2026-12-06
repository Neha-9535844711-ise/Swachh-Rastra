(function () {

    const style = document.createElement('style');

    style.textContent = `
        #sr-chat-btn {
            position: fixed;
            right: 20px;
            bottom: 20px;
            width: 58px;
            height: 58px;
            border-radius: 50%;
            border: none;
            background: #1b5e20;
            color: #fff;
            font-size: 26px;
            box-shadow: 0 4px 14px rgba(0,0,0,.3);
            cursor: pointer;
            z-index: 1050;
        }

        #sr-chat-panel {
            position: fixed;
            right: 20px;
            bottom: 90px;
            width: 350px;
            max-width: calc(100vw - 40px);
            height: 470px;
            max-height: calc(100vh - 120px);
            background: #fff;
            border-radius: 14px;
            box-shadow: 0 8px 30px rgba(0,0,0,.25);
            display: none;
            flex-direction: column;
            overflow: hidden;
            z-index: 1050;
        }

        #sr-chat-panel.open {
            display: flex;
        }

        #sr-chat-head {
            background: #1b5e20;
            color: #fff;
            padding: 12px 14px;
            font-weight: 600;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        #sr-chat-head button {
            background: none;
            border: none;
            color: #fff;
            font-size: 20px;
            cursor: pointer;
        }

        #sr-chat-msgs {
            flex: 1;
            overflow-y: auto;
            padding: 12px;
            background: #f4f6f5;
        }

        .sr-msg {
            max-width: 85%;
            padding: 8px 12px;
            border-radius: 12px;
            margin-bottom: 8px;
            font-size: 14px;
            line-height: 1.4;
            white-space: pre-wrap;
            word-wrap: break-word;
        }

        .sr-msg.bot {
            background: #fff;
            border: 1px solid #e0e0e0;
        }

        .sr-msg.user {
            background: #2e7d32;
            color: #fff;
            margin-left: auto;
        }

        #sr-chat-chips {
            padding: 6px 10px 0;
            background: #f4f6f5;
            display: flex;
            gap: 6px;
            flex-wrap: wrap;
        }

        .sr-chip {
            font-size: 12px;
            padding: 4px 10px;
            border: 1px solid #1b5e20;
            color: #1b5e20;
            background: #fff;
            border-radius: 999px;
            cursor: pointer;
        }

        #sr-chat-form {
            display: flex;
            gap: 6px;
            padding: 10px;
            border-top: 1px solid #e0e0e0;
            background: #fff;
        }

        #sr-chat-input {
            flex: 1;
            border: 1px solid #ccc;
            border-radius: 8px;
            padding: 8px 10px;
            font-size: 14px;
        }

        #sr-chat-send {
            background: #1b5e20;
            color: #fff;
            border: none;
            border-radius: 8px;
            padding: 0 14px;
            cursor: pointer;
        }
    `;

    document.head.appendChild(style);


    const wrapper = document.createElement('div');

    wrapper.innerHTML = `
        <button id="sr-chat-btn"
                title="Ask Swachh Assistant">
            💬
        </button>

        <div id="sr-chat-panel">

            <div id="sr-chat-head">
                <span>🌿 Swachh Assistant</span>

                <button id="sr-chat-close">
                    ×
                </button>
            </div>

            <div id="sr-chat-msgs"></div>

            <div id="sr-chat-chips"></div>

            <form id="sr-chat-form">

                <input
                    id="sr-chat-input"
                    type="text"
                    placeholder="Ask me anything..."
                    autocomplete="off"
                    maxlength="500">

                <button
                    id="sr-chat-send"
                    type="submit">
                    Send
                </button>

            </form>

        </div>
    `;

    document.body.appendChild(wrapper);


    const btn = document.getElementById('sr-chat-btn');
    const panel = document.getElementById('sr-chat-panel');
    const msgs = document.getElementById('sr-chat-msgs');
    const chips = document.getElementById('sr-chat-chips');
    const form = document.getElementById('sr-chat-form');
    const input = document.getElementById('sr-chat-input');

    const history = [];


    const suggestions = [
        'How do I report garbage?',
        'What does IN_PROGRESS mean?',
        'How does the vehicle tracker work?'
    ];


    suggestions.forEach(function (text) {

        const chip = document.createElement('button');

        chip.type = 'button';
        chip.className = 'sr-chip';
        chip.textContent = text;

        chip.addEventListener('click', function () {
            send(text);
        });

        chips.appendChild(chip);
    });


    function addMessage(text, who) {

        const div = document.createElement('div');

        div.className = 'sr-msg ' + who;
        div.textContent = text;

        msgs.appendChild(div);

        msgs.scrollTop = msgs.scrollHeight;

        return div;
    }


    async function send(text) {

        text = text.trim();

        if (!text) {
            return;
        }

        chips.style.display = 'none';

        addMessage(text, 'user');

        input.value = '';

        const typing = addMessage('Typing...', 'bot');


        try {

            const response = await fetch(
                '/api/assistant/chat',
                {
                    method: 'POST',

                    headers: {
                        'Content-Type': 'application/json'
                    },

                    body: JSON.stringify({
                        message: text,
                        history: history.slice(-10)
                    })
                }
            );


            const data = response.ok
                ? await response.json()
                : null;


            const reply =
                data && data.reply
                    ? data.reply
                    : 'Sorry, I could not answer that right now. Please try again.';


            typing.textContent = reply;


            history.push({
                role: 'user',
                content: text
            });


            history.push({
                role: 'assistant',
                content: reply
            });


        } catch (err) {

            typing.textContent =
                'Network error. Please try again.';
        }


        msgs.scrollTop = msgs.scrollHeight;
    }


    btn.addEventListener('click', function () {

        panel.classList.toggle('open');


        if (
            panel.classList.contains('open') &&
            msgs.children.length === 0
        ) {

            addMessage(
                "Hi! I'm your Swachh Assistant. I can help you report garbage, understand statuses, and use the vehicle tracker. How can I help?",
                'bot'
            );
        }


        if (panel.classList.contains('open')) {
            input.focus();
        }

    });


    document
        .getElementById('sr-chat-close')
        .addEventListener('click', function () {

            panel.classList.remove('open');

        });


    form.addEventListener('submit', function (e) {

        e.preventDefault();

        send(input.value);

    });

})();