-- Product catalogue (simplified model). Fictional tickers and prices.
-- Risk ratings run from 1 (lowest) to 5 (highest).

-- Equity
INSERT INTO product (ticker, name, asset_class, risk_rating, current_price) VALUES ('EQLOW', 'Low Volatility Equity ETF',   'EQUITY', 2, 28.7500);
INSERT INTO product (ticker, name, asset_class, risk_rating, current_price) VALUES ('EQIDX', 'Canadian Equity Index ETF',   'EQUITY', 3, 35.2000);
INSERT INTO product (ticker, name, asset_class, risk_rating, current_price) VALUES ('EQGRO', 'US Growth Equity ETF',        'EQUITY', 4, 88.4000);
INSERT INTO product (ticker, name, asset_class, risk_rating, current_price) VALUES ('EQEMG', 'Emerging Markets Equity ETF', 'EQUITY', 5, 22.1500);

-- Fixed income
INSERT INTO product (ticker, name, asset_class, risk_rating, current_price) VALUES ('FIGOV', 'Government Bond ETF', 'FIXED_INCOME', 1, 24.1000);
INSERT INTO product (ticker, name, asset_class, risk_rating, current_price) VALUES ('FICOR', 'Corporate Bond ETF',  'FIXED_INCOME', 2, 19.8500);
INSERT INTO product (ticker, name, asset_class, risk_rating, current_price) VALUES ('FIHYD', 'High Yield Bond ETF', 'FIXED_INCOME', 3, 17.6000);

-- Cash
INSERT INTO product (ticker, name, asset_class, risk_rating, current_price) VALUES ('CASHX', 'High Interest Savings ETF', 'CASH', 1, 50.0000);


-- Demo clients (fictional). Each one shows a different outcome of the workflow.

-- 1. CONSERVATIVE, drifted, with a compliance problem.
--    Equity ~9.7% (target 30) -> BUY more EQGRO, but EQGRO is risk 4 > max 2 -> FLAGGED.
--    Fixed income ~79.3% (target 60) -> SELL FIGOV. Cash ~11.0% (target 10) -> within tolerance.
INSERT INTO client (name, risk_profile, created_at) VALUES ('Avery Morgan', 'CONSERVATIVE', CURRENT_TIMESTAMP);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Avery Morgan'), (SELECT id FROM product WHERE ticker = 'EQGRO'), 10.0000);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Avery Morgan'), (SELECT id FROM product WHERE ticker = 'FIGOV'), 300.0000);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Avery Morgan'), (SELECT id FROM product WHERE ticker = 'CASHX'), 20.0000);

-- 2. BALANCED, on target (~60 / 35 / 5) -> no trades proposed.
INSERT INTO client (name, risk_profile, created_at) VALUES ('Jordan Blake', 'BALANCED', CURRENT_TIMESTAMP);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Jordan Blake'), (SELECT id FROM product WHERE ticker = 'EQIDX'), 170.0000);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Jordan Blake'), (SELECT id FROM product WHERE ticker = 'FICOR'), 176.0000);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Jordan Blake'), (SELECT id FROM product WHERE ticker = 'CASHX'), 10.0000);

-- 3. GROWTH, drifted, all trades compliant (suitability and concentration).
--    Equity ~90.7% (target 85) -> SELL EQIDX and EQGRO proportionally.
--    Fixed income ~3.6% (target 15) -> BUY FIGOV, risk 1, ends at 15% of portfolio -> APPROVED.
--    Cash ~5.7% (target 0) -> SELL all CASHX.
INSERT INTO client (name, risk_profile, created_at) VALUES ('Sam Rivera', 'GROWTH', CURRENT_TIMESTAMP);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Sam Rivera'), (SELECT id FROM product WHERE ticker = 'EQIDX'), 240.0000);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Sam Rivera'), (SELECT id FROM product WHERE ticker = 'EQGRO'), 40.0000);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Sam Rivera'), (SELECT id FROM product WHERE ticker = 'FIGOV'), 20.0000);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Sam Rivera'), (SELECT id FROM product WHERE ticker = 'CASHX'), 15.0000);

-- 4. BALANCED, drifted, with a concentration problem.
--    Equity ~19.1% (target 60) -> BUY EQIDX. Risk 3 = max 3 passes suitability, but EQIDX
--    would become ~60% of the portfolio, above the 40% limit -> FLAGGED.
--    Fixed income ~75.5% (target 35) -> SELL FICOR. Cash ~5.4% (target 5) -> within tolerance.
INSERT INTO client (name, risk_profile, created_at) VALUES ('Casey Lin', 'BALANCED', CURRENT_TIMESTAMP);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Casey Lin'), (SELECT id FROM product WHERE ticker = 'EQIDX'), 50.0000);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Casey Lin'), (SELECT id FROM product WHERE ticker = 'FICOR'), 350.0000);
INSERT INTO holding (client_id, product_id, quantity) VALUES ((SELECT id FROM client WHERE name = 'Casey Lin'), (SELECT id FROM product WHERE ticker = 'CASHX'), 10.0000);
