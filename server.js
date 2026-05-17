const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');

const app = express();
app.use(express.json());
app.use(cors());

// MongoDB Connection
mongoose.connect('mongodb://127.0.0.1:27017/budakattu_sante')
    .then(() => console.log('✅ MongoDB Connected Successfully'))
    .catch(err => console.log('❌ MongoDB Connection Error:', err));

// --- MongoDB Schemas ---

const UserSchema = new mongoose.Schema({
    username: { type: String, required: true, unique: true },
    pin: { type: String, required: true },
    role: { type: String, required: true, enum: ['Seller', 'Buyer'] }
});

// Updated Schema to match ProductRequest and Supply Log requirements
const ProductSchema = new mongoose.Schema({
    name: { type: String, required: true },
    description: { type: String, required: true },
    price: { type: String, required: true },
    quality: { type: String, required: true },
    sourceFamilyName: { type: String, required: true },
    villageName: { type: String, required: true },
    stockLimit: { type: Number, required: true }
});

const User = mongoose.model('User', UserSchema);
const Product = mongoose.model('Product', ProductSchema);

// --- API Routes ---

// Seller Registration
app.post('/api/auth/register', async (req, res) => {
    try {
        const { username, pin, role } = req.body;
        const existingUser = await User.findOne({ username });
        if (existingUser) {
            return res.status(400).json({ success: false, message: 'Tribe already registered' });
        }

        const newUser = new User({ username, pin, role: role || 'Seller' });
        await newUser.save();
        res.status(201).json({ success: true, message: 'Registration successful' });
    } catch (error) {
        res.status(500).json({ success: false, message: 'Server error: ' + error.message });
    }
});

// General Login
app.post('/api/auth/login', async (req, res) => {
    try {
        const { username, pin } = req.body;
        const user = await User.findOne({ username, pin });

        if (user) {
            res.json({
                success: true,
                message: 'Login successful',
                role: user.role,
                username: user.username
            });
        } else {
            res.status(401).json({
                success: false,
                message: 'Invalid credentials',
                role: null,
                username: null
            });
        }
    } catch (error) {
        res.status(500).json({
            success: false,
            message: 'Server error',
            role: null,
            username: null
        });
    }
});

// Buyer Login & Auto-Registration
app.post('/api/auth/buyer-login', async (req, res) => {
    try {
        const { username, pin } = req.body;
        let user = await User.findOne({ pin });

        if (user) {
            res.json({
                success: true,
                message: `Welcome back, ${user.username}!`,
                role: user.role,
                username: user.username
            });
        } else {
            const newUser = new User({
                username: username,
                pin: pin,
                role: 'Buyer'
            });
            await newUser.save();

            res.status(201).json({
                success: true,
                message: 'Buyer profile created successfully',
                role: newUser.role,
                username: newUser.username
            });
        }
    } catch (error) {
        res.status(500).json({
            success: false,
            message: 'Buyer login error: ' + error.message,
            role: null,
            username: null
        });
    }
});

// Add New Product (Updated with extra fields)
app.post('/api/products/add', async (req, res) => {
    try {
        const { name, description, price, quality, sourceFamilyName, villageName, stockLimit } = req.body;
        const newProduct = new Product({
            name,
            description,
            price,
            quality,
            sourceFamilyName,
            villageName,
            stockLimit
        });
        await newProduct.save();
        res.json({ success: true, message: 'Harvest added successfully' });
    } catch (error) {
        res.status(400).json({ success: false, message: 'Failed to add product: ' + error.message });
    }
});

const PORT = 5000;
app.listen(PORT, () => console.log(`🚀 Budakattu Sante Server running on port ${PORT}`));
