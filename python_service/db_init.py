import pymysql

# Database Configuration
config = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '123456',
    'cursorclass': pymysql.cursors.DictCursor
}

def apply_sql_file(filename):
    print(f"Connecting to database...")
    # Connect without DB first to ensure creation
    conn = pymysql.connect(host=config['host'], port=config['port'], user=config['user'], password=config['password'])
    
    try:
        with conn.cursor() as cursor:
            print(f"Reading {filename}...")
            with open(filename, 'r', encoding='utf-8') as f:
                sql_content = f.read()

            # Split by semicolon, but handle cases roughly
            # Since init.sql might have delimiters or complex blocks, simple splitting is risky but init.sql here is simple.
            statements = sql_content.split(';')
            
            for statement in statements:
                if statement.strip():
                    try:
                        cursor.execute(statement)
                        print(f"Executed: {statement[:50]}...")
                    except Exception as e:
                        print(f"Error executing statement: {e}")
                        # Continue or break? For DROP/CREATE, maybe continue
        
        conn.commit()
        print("Database initialized successfully.")
    finally:
        conn.close()

if __name__ == "__main__":
    # Adjust path if needed
    apply_sql_file('../sql/init.sql')
