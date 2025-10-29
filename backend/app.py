from flask import Flask, request, jsonify
from models import db, User, Car, Rental
import config
from admin_routes import admin_bp

app = Flask(__name__)
app.config.from_object(config)
db.init_app(app)

# Register admin blueprint after app is created
app.register_blueprint(admin_bp)

# Initialize database and add demo car immediately on app start
with app.app_context():
    db.create_all()
    if not Car.query.first():
        demo_car = Car(model="Toyota Corolla", rate_per_day=45.0, available=True)
        db.session.add(demo_car)
        db.session.commit()

@app.route('/login', methods=['POST'])
def login():
    data = request.get_json()
    user = User.query.filter_by(username=data['username'], password=data['password']).first()
    if user:
        return jsonify({
            "message": "Login successful",
            "user_id": user.id,
            "is_admin": user.is_admin  # return admin flag
        }), 200
    return jsonify({"message": "Invalid credentials"}), 401

@app.route('/cars', methods=['GET'])
def cars():
    cars = Car.query.filter_by(available=True).all()
    result = [{"id": car.id, "model": car.model, "rate_per_day": car.rate_per_day} for car in cars]
    return jsonify(result)

@app.route('/book', methods=['POST'])
def book():
    data = request.get_json()
    car = Car.query.get(data['car_id'])
    if not car or not car.available:
        return jsonify({"message": "Car not available"}), 400
    rental = Rental(
        user_id=data['user_id'],
        car_id=car.id,
        start_date=data['start_date'],
        end_date=data['end_date']
    )
    car.available = False
    db.session.add(rental)
    db.session.commit()
    return jsonify({"message": "Booking successful"})

if __name__ == '__main__':
    app.run(debug=True)
