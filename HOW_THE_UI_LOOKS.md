# 🎨 Πώς Φαίνεται Η Σελίδα

**UI Design Overview**

---

## 🎨 Color Scheme

```
Primary Color:    #16A2AC (Teal)
Secondary Color:  #128A94 (Dark Teal)
Accent Color:     #FDC500 (Yellow/Gold)
Light Color:      #DFF6F8 (Light Teal)
```

---

## 📱 Pages & Design

### 1. **Home Page (index.html)**

```
┌─────────────────────────────────────┐
│  BFit          [Login/Signup]        │
│  (Navbar - Dark Teal)                │
├─────────────────────────────────────┤
│                                     │
│   Welcome to BFit                   │
│                                     │
│  ┌─────────────────────────────────┐│
│  │ Schedule Table (Light Teal Box) ││
│  │ Ώρα   Δευ  Τρι  Τετ  Πεμ... ││
│  │ 08:00  ✓   ✓   ✓   ✓  ││
│  │ 09:00  ✓   ✓   ✓   ✓  ││
│  │ ...                          ││
│  └─────────────────────────────────┘│
│                                     │
└─────────────────────────────────────┘

Background: Teal (#16A2AC)
Text: White
```

### 2. **Login Page (login.html)**

```
┌─────────────────────────────────┐
│  BFit          [Signup]          │
│  (Navbar)                        │
├─────────────────────────────────┤
│                                 │
│          Login                  │
│    ────────────────────         │
│                                 │
│  ┌──────────────────────────┐  │
│  │ Light Teal Box           │  │
│  │                          │  │
│  │ Username                 │  │
│  │ [________________]       │  │
│  │                          │  │
│  │ Password                 │  │
│  │ [________________]       │  │
│  │                          │  │
│  │ [    Login Button    ]   │  │
│  │ (Primary Color)          │  │
│  │                          │  │
│  └──────────────────────────┘  │
│                                 │
└─────────────────────────────────┘
```

### 3. **Rooms Page**

```
┌─────────────────────────────────┐
│  BFit                            │
├─────────────────────────────────┤
│  Available Rooms                │
│                                 │
│  ┌──────────┐  ┌──────────┐    │
│  │ Room 1   │  │ Room 2   │    │
│  │ (Image)  │  │ (Image)  │    │
│  │          │  │          │    │
│  │ Details  │  │ Details  │    │
│  └──────────┘  └──────────┘    │
│                                 │
└─────────────────────────────────┘
```

### 4. **Trainers Page**

```
Similar layout with trainer cards
```

### 5. **Dashboard (After Login)**

```
┌─────────────────────────────────────┐
│  BFit  [Username] [Logout]          │
├─────────────────────────────────────┤
│                                     │
│    Dashboard - Welcome!             │
│                                     │
│  ┌──────────────┐  ┌──────────────┐│
│  │ View Rooms   │  │ My Profile   ││
│  │              │  │              ││
│  │  [250px btn] │  │  [250px btn] ││
│  └──────────────┘  └──────────────┘│
│                                     │
│  ┌──────────────┐  ┌──────────────┐│
│  │Reservations  │  │   Logout     ││
│  │              │  │              ││
│  │  [250px btn] │  │  [250px btn] ││
│  └──────────────┘  └──────────────┘│
│                                     │
└─────────────────────────────────────┘
```

---

## 🎨 Styling Details

### Navbar
- **Background**: Dark Teal (#128A94)
- **Brand**: "BFit" (White text, Yellow "Fit")
- **Links**: White text, Yellow on hover
- **Button**: Outline style with Yellow border

### Containers
- **Background**: Light Teal (#DFF6F8)
- **Border Radius**: 15px (rounded corners)
- **Shadow**: Box shadow for depth
- **Padding**: 20px

### Buttons
- **Primary (Login)**: Yellow (#FDC500) background, black text
- **Hover**: Darker yellow (#E5A900)
- **Secondary**: Outline style
- **Dashboard**: 250px height, scales on hover

### Tables
- **Header**: Light background
- **Rows**: Striped, hoverable
- **Border Radius**: 15px

### Text
- **Headings**: Bold, 2-3rem
- **Body**: Regular size, white on teal
- **Input Labels**: Dark text on light background

---

## 📐 Responsive Design

### Desktop (> 768px)
- Full width layout
- Multi-column grids
- Full-size buttons (250px)

### Tablet (576px - 768px)
- Adjusted layouts
- Medium-size buttons

### Mobile (< 576px)
- Single column
- Smaller buttons (150px)
- Adjusted font sizes

---

## ✨ Key Design Features

1. **Color Consistency**: Teal, Yellow, and White theme throughout
2. **Rounded Corners**: 15px border radius on containers
3. **Shadow Effects**: Box shadows for depth
4. **Hover Effects**: Buttons and links change color on hover
5. **Responsive**: Works on mobile, tablet, and desktop
6. **Professional**: Clean, modern gym branding
7. **Accessible**: Good contrast ratios

---

## 🖼️ Images Used

- `logo.jpg` - BFit logo
- `room1.jpg`, `room2.jpg` - Room images
- `trainer1.jpg`, `trainer2.jpg` - Trainer photos
- `athlete_comic.jpg` - Athlete illustration
- `room_comic.jpg` - Room illustration

---

## 🎯 Overall Feel

The design is:
- ✅ Modern & Professional
- ✅ Gym-themed (Fit/Healthy colors)
- ✅ User-friendly
- ✅ Consistent throughout
- ✅ Mobile-responsive
- ✅ Visually appealing

---

## 🔗 Navigation

**Public Pages:**
- Home (`/`)
- About (`/about`)
- Rooms (`/rooms`)
- Trainers (`/trainers`)
- Contact (`/contact`)
- Login (`/login`)
- Signup (`/signup`)

**Protected Pages (After Login):**
- Athlete Dashboard (`/athlete/dashboard`)
- Athlete Profile
- Reservations
- Admin Dashboard (for admins)

---

## 📋 Current Status

✅ **All HTML templates created**  
✅ **All CSS stylesheets applied**  
✅ **All images in place**  
✅ **Bootstrap integration**  
✅ **Responsive design**  

Everything is ready to display beautifully! 🎉

---

**Now when you access http://localhost:8080/ you'll see a professional, colorful UI!**
