package studiplayer.audio;

public class NotPlayableException extends Exception {

	/*
	 * To suppress the following warning: The serializable class
	 * NotPlayableException does not declare a static final serialVersionUID field
	 * of type long add default value
	 */
	private static final long serialVersionUID = 1L;

	private String pathname, msg, causeMsg;

	// Store the pathname for reference, and msg is passed to parent class Exception
	public NotPlayableException(String pathname, String msg) {
		super(msg);
		this.pathname = pathname;
		this.msg = msg;
		causeMsg = "";
	}

	public NotPlayableException(String pathname, Throwable t) {
		super(t);
		this.pathname = pathname;
		causeMsg = t.getMessage();
	}

	public NotPlayableException(String pathname, String msg, Throwable t) {
		super(msg, t);
		this.pathname = pathname;
		this.msg = msg;
		causeMsg = t.getMessage();
	}

	// For toString Method, additional attributes, causeMsg, msg is used, checked
	// updated as the constructors are called
	// no need to check in toString
	@Override
	public String toString() {
		if (msg == null) {
			msg = "";
		}
		String display = "studiplayer.audio.NotPlayableException: " + msg + ", Pathname: " + pathname + ", Cause: "
				+ causeMsg;

		return display;
	}
}
