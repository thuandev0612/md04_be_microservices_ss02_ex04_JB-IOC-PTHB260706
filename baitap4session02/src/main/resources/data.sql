INSERT INTO public.orders (id, order_number)
VALUES (1, 'ORD-0001')
ON CONFLICT DO NOTHING;
