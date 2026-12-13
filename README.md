# CallMate AI backend
Run with Python 3.10+:
```bash
cd backend
python -m venv .venv
# macOS/Linux: source .venv/bin/activate
# Windows: .venv\\Scripts\\activate
pip install -r requirements.txt
cp .env.example .env
# Add OPENAI_API_KEY to .env for AI-powered responses and summaries
uvicorn main:app --reload --port 8000
```
Endpoints: `GET /health`, `POST /assistant/reply`, `POST /calls/summarize`.

This is an API starter, not a live phone bridge. Connect a compliant cloud telephony
provider/carrier call-forwarding route and realtime speech service for live calls.
Keep API keys on the server.
