from flask import Blueprint, request, jsonify
from models import db, User, Car, Rental
from datetime import datetime

admin_bp = Blueprint('admin', __name__)

# Admin login returns flag
@admin_bp.route('/admin/login', methods=['POST'])
def admin_login():
    data = request.get_json()
    user = User.query.filter_by(username=data['username'], password=data['password'], is_admin=True).first()
    if user:
        return jsonify({"message": "Admin login successful", "user_id": user.id})
    return jsonify({"message": "Invalid admin credentials"}), 401

# Get all cars (vacant and rented)
from datetime import datetime

@admin_bp.route('/admin/cars', methods=['GET'])
def admin_cars():
    cars = Car.query.all()
    car_list = []
    today = datetime.today().date()
    for car in cars:
        rented = not car.available
        bill_amount = None

        if rented:
            # Find active rental for this car (one without returned status or ongoing)
            rental = Rental.query.filter_by(car_id=car.id).order_by(Rental.end_date.desc()).first()
            if rental:
                start_date = datetime.strptime(rental.start_date, '%Y-%m-%d').date()
                end_date = datetime.strptime(rental.end_date, '%Y-%m-%d').date()
                days_taken = (today - start_date).days + 1  # inclusive
                base_days = (end_date - start_date).days + 1
                rate = car.rate_per_day
                # If overdue, add surcharge (e.g., 20% per extra day)
                overdue_days = max(0, days_taken - base_days)
                surcharge = overdue_days * rate * 0.2
                bill_amount = (rate * base_days) + surcharge

        car_list.append({
            "car_id": car.id,
            "model": car.model,
            "available": car.available,
            "rented": rented,
            "bill_amount": round(bill_amount,2) if bill_amount is not None else None
        })
    return jsonify(car_list)


# Check overdue rentals and price hike info
@admin_bp.route('/admin/overdue', methods=['GET'])
def check_overdue():
    today = datetime.today().date()
    overdue_alerts = []
    rentals = Rental.query.all()

    for rental in rentals:
        end_date = datetime.strptime(rental.end_date, '%Y-%m-%d').date()
        if today > end_date:
            car = Car.query.get(rental.car_id)
            days_overdue = (today - end_date).days
            # Simple example price hike calculation
            price_hike = days_overdue * car.rate_per_day * 0.2  # 20% daily surcharge
            overdue_alerts.append({
                "rental_id": rental.id,
                "car_model": car.model,
                "days_overdue": days_overdue,
                "price_hike": round(price_hike, 2)
            })
    return jsonify(overdue_alerts)

# Admin adds new user (normal or admin)
@admin_bp.route('/admin/users', methods=['POST'])
def add_user():
    data = request.get_json()
    if User.query.filter_by(username=data['username']).first():
        return jsonify({"message": "Username already exists"}), 400

    new_user = User(
        username=data['username'],
        password=data['password'],
        is_admin=data.get('is_admin', False)
    )
    db.session.add(new_user)
    db.session.commit()
    return jsonify({"message": "User added successfully", "user_id": new_user.id})

@admin_bp.route('/admin/cars', methods=['POST'])
def add_car():
    data = request.get_json()
    if not data.get('model') or not data.get('rate_per_day'):
        return jsonify({"message": "Missing car model or rate"}), 400
    new_car = Car(
        model=data['model'],
        rate_per_day=float(data['rate_per_day']),
        available=True
    )
    db.session.add(new_car)
    db.session.commit()
    return jsonify({"message": "Car added successfully", "car_id": new_car.id})

