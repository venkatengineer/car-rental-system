from models import db, User
from app import app  # Import your app to get app context

def add_admin(username, password):
    with app.app_context():
        if User.query.filter_by(username=username).first():
            print(f"User {username} already exists.")
            return
        admin_user = User(username=username, password=password, is_admin=True)
        db.session.add(admin_user)
        db.session.commit()
        print(f"Admin user {username} added successfully.")

if __name__ == '__main__':
    add_admin('admin', 'adminpassword')  # Replace with your chosen username and password
