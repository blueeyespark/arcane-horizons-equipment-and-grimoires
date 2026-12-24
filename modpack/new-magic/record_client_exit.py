"""Record the exit status of one authorized disposable Windows client."""
import argparse, ctypes, datetime, json, os
from pathlib import Path
from ctypes import wintypes

p = argparse.ArgumentParser(description=__doc__)
p.add_argument('--pid', type=int, required=True)
p.add_argument('--game', type=Path, required=True)
a = p.parse_args()
assert os.name == 'nt' and a.pid > 0
game = a.game.resolve()
record = json.loads((game/'OFFLINE_CLIENT_PROCESS.json').read_text())
assert record['pid'] == a.pid and Path(record['game_directory']).resolve() == game
kernel = ctypes.WinDLL('kernel32', use_last_error=True)
kernel.OpenProcess.argtypes = [wintypes.DWORD, wintypes.BOOL, wintypes.DWORD]
kernel.OpenProcess.restype = wintypes.HANDLE
kernel.WaitForSingleObject.argtypes = [wintypes.HANDLE, wintypes.DWORD]
kernel.WaitForSingleObject.restype = wintypes.DWORD
kernel.GetExitCodeProcess.argtypes = [wintypes.HANDLE, ctypes.POINTER(wintypes.DWORD)]
kernel.CloseHandle.argtypes = [wintypes.HANDLE]
handle = kernel.OpenProcess(0x00100000 | 0x1000, False, a.pid)
result = dict(pid=a.pid, scope='Exit status only; no command line, account data or game-state changes.')
if not handle:
    result.update(opened=False, winerror=ctypes.get_last_error())
else:
    result['opened'] = True
    try:
        result['wait_status'] = kernel.WaitForSingleObject(handle, 0xFFFFFFFF)
        code = wintypes.DWORD()
        if kernel.GetExitCodeProcess(handle, ctypes.byref(code)):
            result.update(exit_code=code.value, exit_code_hex=f'0x{code.value:08X}')
        else:
            result['winerror'] = ctypes.get_last_error()
    finally:
        kernel.CloseHandle(handle)
result['utc'] = datetime.datetime.now(datetime.timezone.utc).isoformat()
target = game/f'client-exit-{a.pid}.json'
temporary = target.with_suffix('.tmp')
temporary.write_text(json.dumps(result, indent=2)+'\n')
temporary.replace(target)
