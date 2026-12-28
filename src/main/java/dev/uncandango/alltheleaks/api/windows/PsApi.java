package dev.uncandango.alltheleaks.api.windows;

import org.lwjgl.system.APIUtil;
import org.lwjgl.system.NativeType;
import org.lwjgl.system.SharedLibrary;

import static org.lwjgl.system.APIUtil.apiGetFunctionAddress;
import static org.lwjgl.system.Checks.CHECKS;
import static org.lwjgl.system.Checks.check;
import static org.lwjgl.system.JNI.callP;
import static org.lwjgl.system.JNI.callPI;
import static org.lwjgl.system.JNI.callPPPI;

public class PsApi {
	private static final SharedLibrary PSAPI = APIUtil.apiCreateLibrary("psapi");
	private static final SharedLibrary KERNEL32 = APIUtil.apiCreateLibrary("kernel32");

	public static final class Functions {

		private Functions() {
		}

		public static final long
			EmptyWorkingSet = apiGetFunctionAddress(PSAPI, "EmptyWorkingSet"),
			GetProcessMemoryInfo = apiGetFunctionAddress(PSAPI, "GetProcessMemoryInfo"),
			GetCurrentProcess = apiGetFunctionAddress(KERNEL32, "GetCurrentProcess");
	}

	public static SharedLibrary getLibrary() {
		return PSAPI;
	}

	/**
	 * LWJGL has its own {@code Kernel32} class, but not in the version of 1.20.1.
	 */
	@NativeType("HANDLE")
	public static long GetCurrentProcess() {
		long __functionAddress = Functions.GetCurrentProcess;
		if (CHECKS) {
			check(__functionAddress);
		}
		return callP(__functionAddress);
	}

	@NativeType("BOOL")
	private static boolean nEmptyWorkingSet(@NativeType("HANDLE") long hProcess) {
		long __functionAddress = Functions.EmptyWorkingSet;
		if (CHECKS) {
			check(__functionAddress);
			check(hProcess);
		}
		return callPI(hProcess, __functionAddress) != 0;
	}

	public static boolean EmptyWorkingSetOfCurrentProcess() {
		return nEmptyWorkingSet(GetCurrentProcess());
	}

	@NativeType("BOOL")
	public static boolean GetProcessMemoryInfo(@NativeType("HANDLE") long Process,
											   @NativeType("PROCESS_MEMORY_COUNTERS *") long ppsmemCounters,
											   @NativeType("DWORD") int cb) {
		long __functionAddress = Functions.GetProcessMemoryInfo;
		if (CHECKS) {
			check(__functionAddress);
			check(Process);
			check(ppsmemCounters);
		}
		return callPPPI(Process, ppsmemCounters, cb, __functionAddress) != 0;
	}
}
