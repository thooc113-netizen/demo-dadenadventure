import os
import shutil

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, 'src')
BAK = os.path.join(ROOT, 'src_backup_showcase')

if not os.path.exists(BAK):
    raise FileNotFoundError('src_backup_showcase khong ton tai!')

shutil.copytree(BAK, SRC, dirs_exist_ok=True)
print('[OK] Da khoi phuc src goc')
