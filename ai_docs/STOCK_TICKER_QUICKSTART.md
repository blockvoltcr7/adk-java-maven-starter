# StockTicker Quick Start

## Run the Agent

```bash
# From project root
./src/main/resources/scripts/run-stock-ticker.sh

# Or using Maven directly
mvn compile exec:java -Dexec.mainClass=com.example.agent.StockTicker
```

## Access the UI

Open http://localhost:8080 in your browser

## Test Queries

```
What's the stock price of Google?
How much is AAPL trading at?
Give me the price for Microsoft
Compare Tesla and Amazon stock prices
What's the stock price for XYZ? (tests error handling)
```

## Supported Tickers

- **GOOGL / GOOGLE**: $150.25
- **AAPL / APPLE**: $180.50
- **MSFT / MICROSOFT**: $375.80
- **TSLA / TESLA**: $245.30
- **AMZN / AMAZON**: $155.75

## Key Concepts Demonstrated

✅ Custom tool creation with `FunctionTool`  
✅ `@Schema` annotations for LLM tool discovery  
✅ Proper success/error response handling  
✅ Natural language to function call translation  
✅ Mock data implementation pattern

## File Structure

```
StockTicker.java                    # Main agent implementation
run-stock-ticker.sh                 # Launch script
STOCK_TICKER_IMPLEMENTATION.md      # Detailed documentation
```

## Troubleshooting

**Agent won't start?**  
→ Check `.env` file has `GOOGLE_API_KEY` set

**Tool not being called?**  
→ Verify your query mentions stock prices or company names

**Port 8080 in use?**  
→ Run `./src/main/resources/scripts/kill-port-8080.sh`

