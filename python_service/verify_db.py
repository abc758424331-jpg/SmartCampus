import pymysql

# Database Configuration
config = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '123456',
    'db': 'smart_campus',
    'cursorclass': pymysql.cursors.DictCursor
}

def verify_tables():
    print("Connecting to smart_campus database...")
    try:
        conn = pymysql.connect(**config)
        with conn.cursor() as cursor:
            # 1. Show all tables
            print("\n[Current Tables in smart_campus]:")
            cursor.execute("SHOW TABLES")
            tables = cursor.fetchall()
            for t in tables:
                print(f"- {list(t.values())[0]}")
            
            # 2. Describe sys_student
            print("\n[Structure of sys_student]:")
            try:
                cursor.execute("DESCRIBE sys_student")
                columns = cursor.fetchall()
                for col in columns:
                    print(f"  Field: {col['Field']:<15} Type: {col['Type']}")
            except Exception as e:
                print(f"  Error: {e}")

            # 3. Describe sys_teacher
            print("\n[Structure of sys_teacher]:")
            try:
                cursor.execute("DESCRIBE sys_teacher")
                columns = cursor.fetchall()
                for col in columns:
                    print(f"  Field: {col['Field']:<15} Type: {col['Type']}")
            except Exception as e:
                print(f"  Error: {e}")

    except Exception as e:
        print(f"Connection Error: {e}")
    finally:
        if 'conn' in locals() and conn.open:
            conn.close()

if __name__ == "__main__":
    verify_tables()
