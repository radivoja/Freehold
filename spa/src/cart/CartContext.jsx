import React, { createContext, useContext, useState, useEffect } from 'react';
import { useAuth } from '../auth/AuthContext';
import { cartApi } from '../api';

const CartContext = createContext(null);

export function CartProvider({ children }) {
    const { user } = useAuth();
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(false);

    useEffect(() => {
        if (user?.sub) {
            setLoading(true);
            cartApi.get(user.sub)
                .then(setItems)
                .catch(() => setItems([]))
                .finally(() => setLoading(false));
        } else {
            setItems([]);
        }
    }, [user?.sub]);

    async function addItem(goods) {
        const item = await cartApi.add({
            customerId: user.sub,
            goodsId: goods.id,
            goodsName: goods.name,
            sellerId: goods.sellerId,
            unitPrice: goods.price
        });
        setItems(prev => {
            const existing = prev.find(i => i.goodsId === item.goodsId);
            if (existing) {
                return prev.map(i => i.goodsId === item.goodsId ? item : i);
            }
            return [...prev, item];
        });
    }

    async function removeItem(id) {
        await cartApi.remove(id);
        setItems(prev => prev.filter(i => i.id !== id));
    }

    async function updateQuantity(id, quantity) {
        if (quantity <= 0) {
            await removeItem(id);
            return;
        }
        const updated = await cartApi.updateQuantity(id, quantity);
        setItems(prev => prev.map(i => i.id === id ? updated : i));
    }

    async function clearCart() {
        await cartApi.clear(user.sub);
        setItems([]);
    }

    const totalPrice = items.reduce((sum, i) => sum + i.unitPrice * i.quantity, 0);
    const itemCount = items.reduce((sum, i) => sum + i.quantity, 0);

    return (
        <CartContext.Provider value={{ items, itemCount, totalPrice, loading, addItem, removeItem, updateQuantity, clearCart }}>
            {children}
        </CartContext.Provider>
    );
}

export function useCart() {
    const ctx = useContext(CartContext);
    if (!ctx) throw new Error('useCart must be inside CartProvider');
    return ctx;
}
