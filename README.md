# RentTech Application

## 🚀 Overview
Welcome to **RentTech**, a full-stack rental management application designed to streamline the process of renting electronic device chargers. Built with a modern **JavaFX** frontend and a robust **Java** backend integrated with **Firebase**, RentTech offers users a seamless experience to browse, book, and manage charger rentals.

## 🛠️ Technologies Used
- **Java** - Core backend logic and OOP design
- **JavaFX** - Desktop GUI frontend
- **Firebase** - Real-time database and backend services
- **Maven** - Project build and dependency management
- **IntelliJ IDEA** - Development environment

## 📂 Project Structure
```
├── src/main
│   ├── java
│   │   ├── Main.java              # Application entry point
│   │   ├── model
│   │   │   ├── Device.java        # Parent class for rentable devices
│   │   │   ├── Laptop.java        # Subclass of Device
│   │   │   ├── Mobile.java        # Subclass of Device
│   │   │   └── Tablet.java        # Subclass of Device
│   │   ├── controller             # JavaFX controllers for UI screens
│   │   └── service                # Firebase integration & booking logic
│   └── resources                  # FXML layouts, styles, and config files
├── pom.xml                        # Maven project configuration
└── README.md
```

## 🔥 Features
- **User Registration & Login**
- **Browse Available Devices** (Laptops, Mobiles, Tablets, Chargers)
- **Book & Manage Rentals** with real-time availability
- **Device Inventory Management** using OOP inheritance (Device → Laptop/Mobile/Tablet)
- **Firebase-Powered Backend** for real-time data sync
- **Rental History Tracking**

## 📌 How to Run
1. Clone the repository:
   ```
   git clone https://github.com/punammasal18/Rent-Tech-App.git
   ```
2. Open the project in IntelliJ IDEA (as a Maven project).
3. Set up your Firebase project and add your configuration credentials to the `resources` folder.
4. Build the project using Maven:
   ```
   mvn clean install
   ```
5. Run `Main.java` to launch the application.

## 🎯 Design Highlights
RentTech uses object-oriented principles at its core — a `Device` parent class defines shared properties and behavior, while `Laptop`, `Mobile`, and `Tablet` extend it as subclasses, enabling clean polymorphism when handling different rental item types.

## 🌟 Future Enhancements
- Add payment gateway integration for online rental payments
- Build a REST API layer to support a web/mobile client
- Add automated unit testing for booking and inventory logic
- Implement admin dashboard for inventory and analytics

## 🤝 Contributions
Feel free to fork this project and enhance it further! Contributions are welcome.

## 📜 License
This project is open-source under the MIT License.
